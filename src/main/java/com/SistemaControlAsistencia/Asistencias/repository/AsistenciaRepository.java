package com.SistemaControlAsistencia.Asistencias.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.SistemaControlAsistencia.Asistencias.models.AsistenciaEntity;
import com.SistemaControlAsistencia.Asistencias.models.UserEntity;

public interface AsistenciaRepository extends JpaRepository<AsistenciaEntity, Long> {
    Optional<AsistenciaEntity> findByUsuarioAndFecha(UserEntity usuario, LocalDate fecha);
    List<AsistenciaEntity> findByUsuario(UserEntity usuario);
    Optional<AsistenciaEntity> findFirstByUsuarioUsernameAndHoraSalidaIsNull(String username);
    
    @Query("SELECT a FROM AsistenciaEntity a WHERE a.usuario.username = :username AND a.horaSalida IS NULL ORDER BY a.fecha DESC, a.horaEntrada DESC")
    Optional<AsistenciaEntity> findLatestOpenCheckIn(@Param("username") String username);
    //Funcion conteo horas
    @Query(value = 
        "SELECT calcular_horas_trabajadas_por_id(:idAsistencia) FROM DUAL", 
        nativeQuery = true)
    String getTotalHorasFormateadas(@Param("idAsistencia") Long idAsistencia);
    
    //Asistencias por fecha
    @Query("SELECT COUNT(a) FROM AsistenciaEntity a WHERE a.fecha = :today")
    Long countPresentesHoy(@Param("today") LocalDate today);
    //Ver tarde
    @Query("SELECT COUNT(a) FROM AsistenciaEntity a WHERE a.fecha = :today AND a.estado = 'TARDE'")
    Long countTardanzasHoy(@Param("today") LocalDate today);
}