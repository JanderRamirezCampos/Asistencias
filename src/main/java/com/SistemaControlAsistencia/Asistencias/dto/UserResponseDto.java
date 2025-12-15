package com.SistemaControlAsistencia.Asistencias.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserResponseDto {
    private Long idUsuario;
    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String username;
    private String password; 
    private Boolean estado; 
    private Long creadoPor;
    private String creadorName;
    private String createdAt;
    private String updatedAt;
    private Long roleId;
    private String roleName;
}
