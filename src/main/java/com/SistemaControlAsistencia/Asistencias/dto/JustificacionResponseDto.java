package com.SistemaControlAsistencia.Asistencias.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class JustificacionResponseDto {
    
    private Long idJustificacion;
    private Long idUsuario;
    private String nombreUsuario;
    private String tipoJustificacion;
    private String motivo;
    private LocalDate fechaAsistencia;
    private String estado;
    private LocalDateTime fechaSolicitud;
    private String adminAprobadorName;
    private String observacionesAdmin;
}