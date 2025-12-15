package com.SistemaControlAsistencia.Asistencias.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
public class JustificacionRequestDto {
    
    private String tipoJustificacion;
    private String motivo;
    private LocalDate fechaAsistencia;
}
