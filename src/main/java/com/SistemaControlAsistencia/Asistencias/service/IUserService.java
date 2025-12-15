package com.SistemaControlAsistencia.Asistencias.service;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable; 
import org.springframework.data.domain.Page;

import com.SistemaControlAsistencia.Asistencias.commons.ICrudCommonsDto;
import com.SistemaControlAsistencia.Asistencias.dto.UserRequestDto;
import com.SistemaControlAsistencia.Asistencias.dto.UserResponseDto;
import com.SistemaControlAsistencia.Asistencias.models.UserEntity;

public interface IUserService extends ICrudCommonsDto< UserRequestDto, UserResponseDto, Long> {

    List<UserResponseDto> findAll();
    Page<UserResponseDto> findAllPaged(Pageable pageable);
    UserResponseDto findByUsername(String username);
    Optional<UserEntity> findEntityByUsername(String username);
    boolean isCurrentUser(Long userId);
}