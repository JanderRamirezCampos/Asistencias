package com.SistemaControlAsistencia.Asistencias.service;

import java.util.List;

import com.SistemaControlAsistencia.Asistencias.dto.AsistenciaResponseDto; 

public interface AsistenciaService {
    
    AsistenciaResponseDto registrarEntrada(String username);
    
    AsistenciaResponseDto registrarSalida(String username);
    
    List<AsistenciaResponseDto> obtenerHistorial(String username);
}