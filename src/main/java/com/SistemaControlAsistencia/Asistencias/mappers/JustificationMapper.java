package com.SistemaControlAsistencia.Asistencias.mappers;

import com.SistemaControlAsistencia.Asistencias.dto.JustificacionResponseDto;
import com.SistemaControlAsistencia.Asistencias.models.JustificacionEntity;
import java.util.stream.Collectors;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class JustificationMapper {

    public JustificacionResponseDto toDto(JustificacionEntity entity) {
        if (entity == null) {
            return null;
        }

        JustificacionResponseDto dto = new JustificacionResponseDto();
        dto.setIdJustificacion(entity.getIdJustificacion());
        dto.setTipoJustificacion(entity.getTipoJustificacion());
        dto.setMotivo(entity.getMotivo());
        dto.setFechaAsistencia(entity.getFechaAsistencia());
        dto.setEstado(entity.getEstado());
        dto.setFechaSolicitud(entity.getFechaSolicitud());
        
        if (entity.getUser() != null) {
            dto.setIdUsuario(entity.getUser().getIdUsuario());
            dto.setNombreUsuario(entity.getUser().getNombre() + " " + entity.getUser().getApellidoPaterno());
        }
        
        if (entity.getAdmin() != null) {
            dto.setAdminAprobadorName(entity.getAdmin().getNombre() + " " + entity.getAdmin().getApellidoPaterno());
        }
        
        dto.setObservacionesAdmin(entity.getObservacionesAdmin());
        return dto;
    }

    public List<JustificacionResponseDto> toDtoList(List<JustificacionEntity> entities) {
        return entities.stream().map(this::toDto).collect(Collectors.toList());
    }
}