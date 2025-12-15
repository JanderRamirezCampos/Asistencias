package com.SistemaControlAsistencia.Asistencias.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.SistemaControlAsistencia.Asistencias.models.Role;
import com.SistemaControlAsistencia.Asistencias.repository.IRoleRepository;

import lombok.RequiredArgsConstructor;
@RestController 
@RequiredArgsConstructor 
@RequestMapping("/api/roles")
public class RoleController {
    private final IRoleRepository  roleRepository;

    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'TRABAJADOR')")
    @GetMapping
    public ResponseEntity<List<Role>> getAllRoles() {
        return ResponseEntity.ok(roleRepository.findAll());
    }
    
}
