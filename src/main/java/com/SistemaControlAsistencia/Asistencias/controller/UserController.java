package com.SistemaControlAsistencia.Asistencias.controller;

import java.security.Principal;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.SistemaControlAsistencia.Asistencias.dto.UserRequestDto;
import com.SistemaControlAsistencia.Asistencias.dto.UserResponseDto;
import com.SistemaControlAsistencia.Asistencias.service.IUserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
public class UserController {
    private final IUserService UserService; 
    
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'TRABAJADOR')")
    @GetMapping("/details")
    public ResponseEntity<UserResponseDto> getCurrentUserDetails(Principal principal) {
        String username = principal.getName();
        UserResponseDto userDetails = UserService.findByUsername(username); 
        return ResponseEntity.status(HttpStatus.OK).body(userDetails);
    }
    
    @PreAuthorize("hasRole('ADMINISTRADOR')") 
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> get(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(UserService.findById(id));
    }
    
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','TRABAJADOR')")
    @PostMapping
    public ResponseEntity<UserResponseDto> create(@RequestBody UserRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(UserService.save(dto));
    }
    
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'TRABAJADOR')")
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto> update(@PathVariable Long id, @RequestBody UserRequestDto dto) {
        return ResponseEntity.status(HttpStatus.OK).body(UserService.update(id, dto));
    }
    
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<UserResponseDto> delete(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(UserService.delete(id));
    }
    
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @GetMapping
    public ResponseEntity<Iterable<UserResponseDto>> getAll() {
        return ResponseEntity.status(HttpStatus.OK).body(UserService.findAll());
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @GetMapping("/paged")
    public ResponseEntity<Page<UserResponseDto>> getAllPaged(Pageable pageable) 
    {
        Page<UserResponseDto> userPage = UserService.findAllPaged(pageable);
        
        return ResponseEntity.status(HttpStatus.OK).body(userPage);
    }

}