package com.SistemaControlAsistencia.Asistencias.service.impl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.SistemaControlAsistencia.Asistencias.dto.AsistenciaResponseDto; 
import com.SistemaControlAsistencia.Asistencias.exception.ResourceNotFoundException;
import com.SistemaControlAsistencia.Asistencias.exception.ValidatedRequestException;
import com.SistemaControlAsistencia.Asistencias.mappers.AsistenciaMapper;
import com.SistemaControlAsistencia.Asistencias.models.AsistenciaEntity;
import com.SistemaControlAsistencia.Asistencias.models.UserEntity;
import com.SistemaControlAsistencia.Asistencias.repository.AsistenciaRepository;
import com.SistemaControlAsistencia.Asistencias.repository.UserRepository;
import com.SistemaControlAsistencia.Asistencias.service.AsistenciaService; 
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
@Service
@RequiredArgsConstructor
public class AsistenciaServiceImpl implements AsistenciaService { 
    
    private final AsistenciaRepository asistenciaRepository;
    private final UserRepository userRepository;

    private static final LocalTime HORA_ENTRADA_OFICIAL = LocalTime.of(8, 0); 
    private static final int MINUTOS_TOLERANCIA = 15;

    @Override 
    @Transactional
    public AsistenciaResponseDto registrarEntrada(String username) {
        UserEntity usuario = userRepository.getByUserName(username)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        
        LocalDate hoy = LocalDate.now();
        
        Optional<AsistenciaEntity> asistenciaExistenteHoy = asistenciaRepository.findByUsuarioAndFecha(usuario, hoy);

        if (asistenciaExistenteHoy.isPresent()) {
            throw new ValidatedRequestException("Ya existe un registro de asistencia para la fecha de hoy (" + hoy.toString() + "). Solo se permite una entrada diaria.");
        }

        LocalTime ahora = LocalTime.now();
        String estadoAsistencia = "A TIEMPO";
        String obs = "";

        if (ahora.isAfter(HORA_ENTRADA_OFICIAL.plusMinutes(MINUTOS_TOLERANCIA))) {
            estadoAsistencia = "TARDE";
            long minutosTarde = Duration.between(HORA_ENTRADA_OFICIAL, ahora).toMinutes();
            obs = "Llegada tarde por " + minutosTarde + " minutos";
        }

        AsistenciaEntity asistencia = AsistenciaEntity.builder()
            .usuario(usuario)
            .fecha(hoy)
            .horaEntrada(ahora)
            .estado(estadoAsistencia)
            .observacion(obs)
            .build();

        AsistenciaEntity savedAsistencia = asistenciaRepository.save(asistencia);
        return AsistenciaMapper.toResponseDto(savedAsistencia);
    }

    @Override 
    @Transactional
    public AsistenciaResponseDto registrarSalida(String username) {
        AsistenciaEntity asistencia = asistenciaRepository.findLatestOpenCheckIn(username)
                .orElseThrow(() -> new ValidatedRequestException("No tienes una entrada abierta para marcar salida."));

        Long idAsistencia = asistencia.getIdAsistencia();
        LocalTime horaSalida = LocalTime.now();

        asistencia.setHoraSalida(horaSalida);
        
        if(!"TARDE".equals(asistencia.getEstado())) {
             asistencia.setEstado("COMPLETADO");
        }
        
        AsistenciaEntity savedAsistencia = asistenciaRepository.save(asistencia);
        
        String totalHorasFormateadas = asistenciaRepository.getTotalHorasFormateadas(idAsistencia);
        
        AsistenciaResponseDto dto = AsistenciaMapper.toResponseDto(savedAsistencia);
        
        dto.setTotalHoras(totalHorasFormateadas); 
        
        return dto;
    }

    @Override 
    public List<AsistenciaResponseDto> obtenerHistorial(String username) {
        UserEntity usuario = userRepository.getByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        
        List<AsistenciaEntity> entidades = asistenciaRepository.findByUsuario(usuario);
        
        return entidades.stream()
            .map(entity -> {
                AsistenciaResponseDto dto = AsistenciaMapper.toResponseDto(entity);
                
                if (entity.getHoraSalida() != null) {
                    
                    String totalHoras = asistenciaRepository.getTotalHorasFormateadas(entity.getIdAsistencia());
                    dto.setTotalHoras(totalHoras); 
                } else {
                    
                    LocalDateTime entrada = LocalDateTime.of(entity.getFecha(), entity.getHoraEntrada());
                    
                    Duration duration = Duration.between(entrada, LocalDateTime.now());
                    
                    dto.setTiempoTransitadoSegs(duration.getSeconds()); 
                    
                } 
                
                return dto;
            })
            .collect(Collectors.toList());
    }

      
}