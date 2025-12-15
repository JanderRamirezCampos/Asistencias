package com.SistemaControlAsistencia.Asistencias.service.impl;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.SistemaControlAsistencia.Asistencias.dto.JustificacionRequestDto;
import com.SistemaControlAsistencia.Asistencias.dto.JustificacionResponseDto;
import com.SistemaControlAsistencia.Asistencias.exception.ResourceNotFoundException;
import com.SistemaControlAsistencia.Asistencias.exception.ValidatedRequestException;
import com.SistemaControlAsistencia.Asistencias.mappers.JustificationMapper;
import com.SistemaControlAsistencia.Asistencias.models.UserEntity;
import com.SistemaControlAsistencia.Asistencias.repository.IJustificacionRepository;
import com.SistemaControlAsistencia.Asistencias.repository.UserRepository;
import com.SistemaControlAsistencia.Asistencias.service.IJustificationService;
import com.SistemaControlAsistencia.Asistencias.dto.JustificacionApprovalDto;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.SistemaControlAsistencia.Asistencias.models.JustificacionEntity;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class JustificationServiceImpl implements IJustificationService {

    private final IJustificacionRepository justificacionRepository;
    private final UserRepository userRepository; 
    private final JustificationMapper justificationMapper;

    @Override
    @Transactional
    public JustificacionResponseDto solicitarJustificacion(Long userId, JustificacionRequestDto requestDto) {
        UserEntity userEntity = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (requestDto.getFechaAsistencia().isAfter(LocalDate.now())) {
            throw new ValidatedRequestException("No se puede justificar una fecha futura.");
        }
        
        Optional<JustificacionEntity> existingPending = justificacionRepository
                .findByUser_IdUsuarioAndFechaAsistenciaAndEstado(userId, requestDto.getFechaAsistencia(), "PENDIENTE");

        if (existingPending.isPresent()) {
            throw new ValidatedRequestException("Ya existe una solicitud pendiente para esta fecha.");
        }

        JustificacionEntity justificacion = JustificacionEntity.builder()
                .user(userEntity)
                .tipoJustificacion(requestDto.getTipoJustificacion())
                .motivo(requestDto.getMotivo())
                .fechaAsistencia(requestDto.getFechaAsistencia())
                .estado("PENDIENTE")
                .build();

        JustificacionEntity saved = justificacionRepository.save(justificacion);
        return justificationMapper.toDto(saved);
    }

    @Override
    @Transactional
    public JustificacionResponseDto aprobarJustificacion(Long adminId, JustificacionApprovalDto approvalDto) {
        
        JustificacionEntity justificacion = justificacionRepository.findById(approvalDto.getIdJustificacion())
                .orElseThrow(() -> new ResourceNotFoundException("Justificación no encontrada"));
        
        UserEntity adminEntity = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Administrador no encontrado"));

        if (!justificacion.getEstado().equals("PENDIENTE")) {
            throw new ValidatedRequestException("La justificación ya fue procesada.");
        }
        
        String nuevoEstado = approvalDto.getNuevoEstado();
        if (!nuevoEstado.equals("APROBADA") && !nuevoEstado.equals("RECHAZADA")) {
             throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado debe ser 'APROBADA' o 'RECHAZADA'.");
        }

        justificacion.setEstado(nuevoEstado);
        justificacion.setAdmin(adminEntity);
        justificacion.setObservacionesAdmin(approvalDto.getObservacionesAdmin());

        JustificacionEntity updated = justificacionRepository.save(justificacion);
        return justificationMapper.toDto(updated);
    }

    @Override
    public List<JustificacionResponseDto> findPendientes() {
        List<JustificacionEntity> pendientes = justificacionRepository.findByEstado("PENDIENTE");
        return justificationMapper.toDtoList(pendientes);
    }
}