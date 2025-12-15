package com.SistemaControlAsistencia.Asistencias.mappers;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.SistemaControlAsistencia.Asistencias.dto.UserRequestDto;
import com.SistemaControlAsistencia.Asistencias.dto.UserResponseDto;
import com.SistemaControlAsistencia.Asistencias.models.UserEntity;
import com.SistemaControlAsistencia.Asistencias.models.UserRols; 

@Component
public class UserMapper {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public UserEntity toEntity(UserRequestDto dto) {
        return UserEntity.builder()
                .nombre(dto.getNombre())
                .apellidoPaterno(dto.getApellidoPaterno())
                .apellidoMaterno(dto.getApellidoMaterno())
                .username(dto.getUsername())
                .password(dto.getPassword())
                .estado(dto.getEstado())
                .build();
    }

    public UserResponseDto toDto(UserEntity entity) {
        
        
        Optional<UserRols> userRoleOptional = Optional.ofNullable(entity.getUserRols()).flatMap(rols -> rols.stream().findFirst());
        
        return UserResponseDto.builder()
                .idUsuario(entity.getIdUsuario())
                .nombre(entity.getNombre())
                .apellidoPaterno(entity.getApellidoPaterno())
                .apellidoMaterno(entity.getApellidoMaterno())
                .username(entity.getUsername())
                .password(entity.getPassword())
                .estado(entity.getEstado())
                .creadoPor(entity.getCreadoPor() != null ? entity.getCreadoPor().getIdUsuario() : null)
                .creadorName(entity.getCreadoPor() != null ? entity.getCreadoPor().getNombre() : null)
                .createdAt(entity.getCreatedAt() != null ? entity.getCreatedAt().format(FORMATTER) : null)
                .updatedAt(entity.getUpdatedAt() != null ? entity.getUpdatedAt().format(FORMATTER) : null)
                .roleId(userRoleOptional.map(UserRols::getRole).map(role -> role.getId()).orElse(null)) 
                .roleName(userRoleOptional.map(UserRols::getRole).map(role -> role.getName()).orElse(null))
                .build();
    } 
    

    public List<UserResponseDto> toDtoList(List<UserEntity> entities) {
        return entities.stream()
            .map(this::toDto)
            .toList();
    }

    public List<UserEntity> toEntityList(List<UserRequestDto> dtoList) {
        return dtoList.stream()
            .map(this::toEntity)
            .toList();
    }
}