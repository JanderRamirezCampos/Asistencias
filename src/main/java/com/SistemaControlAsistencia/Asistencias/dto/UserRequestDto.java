package com.SistemaControlAsistencia.Asistencias.dto;


import lombok.Builder;
import lombok.Data;
@Data 
@Builder
public class UserRequestDto {
    private Long idUsuario; 
    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String username;
    private String password;
    private Boolean estado;
    private Long creadoPorId;
    private Long roleId;    
    
}
