package com.SistemaControlAsistencia.Asistencias.mappers;

import com.SistemaControlAsistencia.Asistencias.dto.AsistenciaResponseDto;
import com.SistemaControlAsistencia.Asistencias.models.AsistenciaEntity;

public class AsistenciaMapper {

    public static AsistenciaResponseDto toResponseDto(AsistenciaEntity entity) {
        if (entity == null) {
            return null;
        }

        Long idUsuario = entity.getUsuario() != null ? entity.getUsuario().getIdUsuario() : null;
        String username = entity.getUsuario() != null ? entity.getUsuario().getUsername() : null;

        return AsistenciaResponseDto.builder()
            .idAsistencia(entity.getIdAsistencia())
            .idUsuario(idUsuario) 
            .username(username)
            .fecha(entity.getFecha())
            .horaEntrada(entity.getHoraEntrada())
            .horaSalida(entity.getHoraSalida())
            .estado(entity.getEstado())
            .observacion(entity.getObservacion())
            .build();
    }
}