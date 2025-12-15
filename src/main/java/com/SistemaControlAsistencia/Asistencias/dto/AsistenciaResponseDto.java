package com.SistemaControlAsistencia.Asistencias.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AsistenciaResponseDto {
    private Long idAsistencia;
    private Long idUsuario; 
    private String username;
    private LocalDate fecha;
    private LocalTime horaEntrada;
    private LocalTime horaSalida; 
    private String estado; 
    private String observacion; 
    private String totalHoras;
    private Long tiempoTransitadoSegs;
}