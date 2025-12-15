package com.SistemaControlAsistencia.Asistencias.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class ReporteAsistenciaDto {
    private String nombreCompleto;
    private Long diasTrabajados;
    private String horasTotales;
    private Long tardanzas;
    private Long ausencias;
    private String eficiencia;
}