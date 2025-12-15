package com.SistemaControlAsistencia.Asistencias.service;

import java.util.List;

import com.SistemaControlAsistencia.Asistencias.dto.JustificacionApprovalDto;
import com.SistemaControlAsistencia.Asistencias.dto.JustificacionRequestDto;
import com.SistemaControlAsistencia.Asistencias.dto.JustificacionResponseDto;

public interface IJustificationService {
    JustificacionResponseDto solicitarJustificacion(Long userId, JustificacionRequestDto requestDto);

    JustificacionResponseDto aprobarJustificacion(Long adminId, JustificacionApprovalDto approvalDto);

    List<JustificacionResponseDto> findPendientes();
}
