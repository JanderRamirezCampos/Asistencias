package com.SistemaControlAsistencia.Asistencias.service;
import com.SistemaControlAsistencia.Asistencias.dto.AsistenciaResponseDto;
import com.SistemaControlAsistencia.Asistencias.dto.ReporteAsistenciaDto;

import java.time.LocalDate;
import java.util.List;
public interface IAsistenciaReporteService {
    //Reprote total por periodo
    List<ReporteAsistenciaDto> obtenerReporteGeneral(String fechaInicioStr, String fechaFinStr, Long idUsuario);
    //Reporte por usuario y periodo
    List<AsistenciaResponseDto> getReporteAsistencias(Long usuarioId, LocalDate fechaInicio, LocalDate fechaFin);
}
