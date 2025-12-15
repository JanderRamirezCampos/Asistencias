package com.SistemaControlAsistencia.Asistencias.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.SistemaControlAsistencia.Asistencias.dto.AsistenciaResponseDto; 
import com.SistemaControlAsistencia.Asistencias.dto.ReporteAsistenciaDto;
import com.SistemaControlAsistencia.Asistencias.service.IAsistenciaReporteService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.OPTIONS}) 
public class AsistenciaReporteController {

    private final IAsistenciaReporteService reporteService;

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @GetMapping("/generarReporte")
    public ResponseEntity<List<ReporteAsistenciaDto>> generarReporte(
        @RequestParam("fechaInicio") String fechaInicio,
        @RequestParam("fechaFin") String fechaFin, @RequestParam(required = false) Long idUsuario) {
        
        List<ReporteAsistenciaDto> reporte = reporteService.obtenerReporteGeneral(fechaInicio, fechaFin, idUsuario);
        return ResponseEntity.ok(reporte);
    }

    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'TRABAJADOR')")
    @GetMapping("/reporteUsuario/{usuarioId}")
    public ResponseEntity<List<AsistenciaResponseDto>> getReporte(
        @PathVariable Long usuarioId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) 
    {
        List<AsistenciaResponseDto> reporte = reporteService.getReporteAsistencias(
            usuarioId, fechaInicio, fechaFin
        );
        return ResponseEntity.ok(reporte);
    }
}