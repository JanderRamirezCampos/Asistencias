package com.SistemaControlAsistencia.Asistencias.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.SistemaControlAsistencia.Asistencias.models.JustificacionEntity;

public interface IJustificacionRepository extends JpaRepository<JustificacionEntity, Long> {

    List<JustificacionEntity> findByEstado(String estado);

    Optional<JustificacionEntity> findByUser_IdUsuarioAndFechaAsistenciaAndEstado(Long userId, LocalDate fechaAsistencia, String estado);
}