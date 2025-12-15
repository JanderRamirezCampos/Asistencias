package com.SistemaControlAsistencia.Asistencias.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.SistemaControlAsistencia.Asistencias.dto.AsistenciaResponseDto; 
import com.SistemaControlAsistencia.Asistencias.service.impl.AsistenciaServiceImpl;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/asistencia")
@RequiredArgsConstructor
public class AsistenciaController {
    private final AsistenciaServiceImpl asistenciaService;
    
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'TRABAJADOR')")
    @PostMapping("/checkin")
    public ResponseEntity<AsistenciaResponseDto> checkIn(Principal principal) {
        AsistenciaResponseDto asistencia = asistenciaService.registrarEntrada(principal.getName());
        return ResponseEntity.ok(asistencia);
    }

    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'TRABAJADOR')")
    @PostMapping("/checkout")
    public ResponseEntity<AsistenciaResponseDto> checkOut(Principal principal) {
        AsistenciaResponseDto asistencia = asistenciaService.registrarSalida(principal.getName());
        return ResponseEntity.ok(asistencia);
    }

    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'TRABAJADOR')")
    @GetMapping("/historial")
    public ResponseEntity<List<AsistenciaResponseDto>> historial(Principal principal) {
        return ResponseEntity.ok(asistenciaService.obtenerHistorial(principal.getName()));
    }
}