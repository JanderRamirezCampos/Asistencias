package com.SistemaControlAsistencia.Asistencias.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AsistenciaRequestDto {
    
    private String observacionSalida;
}