package com.SistemaControlAsistencia.Asistencias.dto;

import lombok.Data;

@Data
public class JustificacionApprovalDto {
    
    private Long idJustificacion;
    private String nuevoEstado; 
    private String observacionesAdmin;
}