package com.SistemaControlAsistencia.Asistencias.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.SistemaControlAsistencia.Asistencias.Jwt.JwtUtil;
import com.SistemaControlAsistencia.Asistencias.service.impl.IUserServiceImpl;
import com.SistemaControlAsistencia.Asistencias.models.UserEntity; // Importar la entidad

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;
    
    private final IUserServiceImpl userServiceImpl; 
    private final JwtUtil jwtUtil;

    public AuthController(JwtUtil jwtUtil, IUserServiceImpl userServiceImpl) {
        this.jwtUtil = jwtUtil;
        this.userServiceImpl = userServiceImpl;
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password) {

        try {
            Authentication auth = this.authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
            );

            UserDetails userDetails = (UserDetails) auth.getPrincipal();
            String principalUsername = userDetails.getUsername();
            UserEntity userEntity = userServiceImpl.findEntityByUsername(principalUsername)
                                         .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado después de autenticación."));
            Long userId = userEntity.getIdUsuario();
            List<String> roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .distinct()
                .collect(Collectors.toList());
            return jwtUtil.generateToken(userId, principalUsername, roles);
        } catch (AuthenticationException e) {
            System.err.println(e.getMessage());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        }
    }
}