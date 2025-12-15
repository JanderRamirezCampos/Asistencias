package com.SistemaControlAsistencia.Asistencias.controller;

import com.SistemaControlAsistencia.Asistencias.service.IJustificationService;
import com.SistemaControlAsistencia.Asistencias.service.IUserService;
import com.SistemaControlAsistencia.Asistencias.dto.JustificacionRequestDto;
import com.SistemaControlAsistencia.Asistencias.dto.JustificacionApprovalDto;
import com.SistemaControlAsistencia.Asistencias.dto.JustificacionResponseDto;
import com.SistemaControlAsistencia.Asistencias.exception.ResourceNotFoundException;
import com.SistemaControlAsistencia.Asistencias.models.UserEntity;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/justificaciones")
public class JustificationController {
    
    private final IJustificationService justificationService;
    private final IUserService userService;

    public JustificationController(IJustificationService justificationService, IUserService userService) {
        this.justificationService = justificationService;
        this.userService = userService;
    }

    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'TRABAJADOR')")
    @PostMapping("/solicitar")
    public ResponseEntity<JustificacionResponseDto> solicitar(Principal principal, @RequestBody JustificacionRequestDto requestDto) {
        
        String username = principal.getName();
        
        UserEntity userEntity = userService.findEntityByUsername(username)
                                 .orElseThrow(() -> new ResourceNotFoundException("Usuario logueado no encontrado."));
        
        Long userId = userEntity.getIdUsuario();

        JustificacionResponseDto response = justificationService.solicitarJustificacion(userId, requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PutMapping("/aprobar")
    public ResponseEntity<JustificacionResponseDto> aprobar(@RequestBody JustificacionApprovalDto approvalDto, Principal principal) {
        
        String adminUsername = principal.getName();
        Long adminId = userService.findEntityByUsername(adminUsername)
                                  .map(UserEntity::getIdUsuario)
                                  .orElseThrow(() -> new ResourceNotFoundException("Administrador logueado no encontrado."));

        JustificacionResponseDto response = justificationService.aprobarJustificacion(adminId, approvalDto);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @GetMapping("/pendientes")
    public ResponseEntity<List<JustificacionResponseDto>> getPendientes() {
        List<JustificacionResponseDto> pendientes = justificationService.findPendientes();
        return ResponseEntity.status(HttpStatus.OK).body(pendientes);
    }
}