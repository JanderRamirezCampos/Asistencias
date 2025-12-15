package com.SistemaControlAsistencia.Asistencias.service.impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.SistemaControlAsistencia.Asistencias.dto.AsistenciaResponseDto; 
import com.SistemaControlAsistencia.Asistencias.dto.ReporteAsistenciaDto;
import com.SistemaControlAsistencia.Asistencias.exception.ValidatedRequestException;
import com.SistemaControlAsistencia.Asistencias.repository.AsistenciaReporteRepository;
import com.SistemaControlAsistencia.Asistencias.service.IAsistenciaReporteService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class AsistenciaReporteServiceImpl implements IAsistenciaReporteService {

    private final AsistenciaReporteRepository reporteRepository;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private java.sql.Date convertStringToSqlDate(String dateStr, String paramName) {
        try {
            LocalDate localDate = LocalDate.parse(dateStr, DATE_FORMATTER);
            return java.sql.Date.valueOf(localDate);
        } catch (DateTimeParseException e) {
            throw new ValidatedRequestException(
                "Formato de fecha inválido para " + paramName + ". Se esperaba 'yyyy-MM-dd'.", e);
        } catch (Exception e) {
             throw new RuntimeException("Error inesperado en la conversión de fecha: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ReporteAsistenciaDto> obtenerReporteGeneral(String fechaInicioStr, String fechaFinStr, Long idUsuario) {
        
        java.sql.Date sqlFechaInicio = convertStringToSqlDate(fechaInicioStr, "fechaInicioStr");
        java.sql.Date sqlFechaFin = convertStringToSqlDate(fechaFinStr, "fechaFinStr");
        
        return reporteRepository.ejecutarProcedimientoReporte(sqlFechaInicio, sqlFechaFin, idUsuario); 
    }

    @Override
    public List<AsistenciaResponseDto> getReporteAsistencias(Long usuarioId, LocalDate fechaInicio, LocalDate fechaFin) {
        
        return reporteRepository.listarAsistenciasPorPeriodo(fechaInicio, fechaFin, usuarioId);
    } 
}