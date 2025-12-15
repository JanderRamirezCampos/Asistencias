package com.SistemaControlAsistencia.Asistencias.repository;

import java.util.List;
import java.util.stream.Collectors;
import java.sql.Date;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

import com.SistemaControlAsistencia.Asistencias.dto.AsistenciaResponseDto; 
import com.SistemaControlAsistencia.Asistencias.dto.ReporteAsistenciaDto;

@Repository
public class AsistenciaReporteRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @SuppressWarnings("unchecked")
    public List<ReporteAsistenciaDto> ejecutarProcedimientoReporte(Date fechaInicio, Date fechaFin, Long idUsuario) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_GENERAR_REPORTE_ASISTENCIA");

        query.registerStoredProcedureParameter("P_FECHA_INICIO", Date.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_FECHA_FIN", Date.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_ID_USUARIO", Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_RECORDSET", void.class, ParameterMode.REF_CURSOR);
        query.setParameter("P_FECHA_INICIO", fechaInicio);
        query.setParameter("P_FECHA_FIN", fechaFin);
        query.setParameter("P_ID_USUARIO", idUsuario);
        query.execute();

        List<Object[]> resultados = query.getResultList();

        return resultados.stream().map(row -> new ReporteAsistenciaDto(
            row[0] != null ? String.valueOf(row[0]) : "",     
            row[1] != null ? ((Number) row[1]).longValue() : 0L,     
            row[2] != null ? String.valueOf(row[2]) : "0h 00m",     
            row[3] != null ? ((Number) row[3]).longValue() : 0L,     
            row[4] != null ? ((Number) row[4]).longValue() : 0L,     
            row[5] != null ? String.valueOf(row[5]) : "0%"           
        )).collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    public List<AsistenciaResponseDto> listarAsistenciasPorPeriodo(LocalDate fechaInicio, LocalDate fechaFin, Long idUsuario) {

        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_LISTAR_ASISTENCIAS_PERIODO");

        query.registerStoredProcedureParameter("P_USUARIO_ID", Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_FECHA_INICIO", Date.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_FECHA_FIN", Date.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_CURSOR_ASISTENCIAS", void.class, ParameterMode.REF_CURSOR);

        query.setParameter("P_USUARIO_ID", idUsuario);
        query.setParameter("P_FECHA_INICIO", Date.valueOf(fechaInicio));
        query.setParameter("P_FECHA_FIN", Date.valueOf(fechaFin));

        query.execute();

        List<Object[]> resultados = query.getResultList();

        return resultados.stream().map(row -> {

            Long idAsistencia = row[0] != null ? ((Number) row[0]).longValue() : null;
            String estado = row[1] != null ? String.valueOf(row[1]) : "";
            LocalDate fecha = row[2] != null ? ((java.sql.Timestamp) row[2]).toLocalDateTime().toLocalDate() : null;
            LocalTime horaEntrada = row[3] != null ? ((java.sql.Timestamp) row[3]).toLocalDateTime().toLocalTime() : null;
            LocalTime horaSalida = row[4] != null ? ((java.sql.Timestamp) row[4]).toLocalDateTime().toLocalTime() : null;

            String observacion = row[5] != null ? String.valueOf(row[5]) : "";

            String nombre = row[6] != null ? String.valueOf(row[6]) : "";
            String apellidoPaterno = row[7] != null ? String.valueOf(row[7]) : "";

            String username = nombre + " " + apellidoPaterno;
            Long tiempoTransitadoSegs = 0L;
            String totalHoras = "00:00:00";

            if (horaEntrada != null && horaSalida != null) {
                Duration duration = Duration.between(horaEntrada, horaSalida);
                tiempoTransitadoSegs = duration.getSeconds();

                long hours = tiempoTransitadoSegs / 3600;
                long minutes = (tiempoTransitadoSegs % 3600) / 60;
                long seconds = tiempoTransitadoSegs % 60;
                totalHoras = String.format("%02d:%02d:%02d", hours, minutes, seconds);
            }

            return AsistenciaResponseDto.builder()
                .idAsistencia(idAsistencia)
                .idUsuario(idUsuario)
                .username(username)
                .fecha(fecha)
                .horaEntrada(horaEntrada)
                .horaSalida(horaSalida)
                .estado(estado)
                .observacion(observacion)
                .totalHoras(totalHoras)
                .tiempoTransitadoSegs(tiempoTransitadoSegs)
                .build();

        }).collect(Collectors.toList());
    }
}