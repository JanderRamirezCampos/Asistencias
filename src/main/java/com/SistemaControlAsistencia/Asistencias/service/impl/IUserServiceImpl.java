package com.SistemaControlAsistencia.Asistencias.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.SistemaControlAsistencia.Asistencias.service.IUserService;
import com.SistemaControlAsistencia.Asistencias.dto.UserRequestDto;
import com.SistemaControlAsistencia.Asistencias.dto.UserResponseDto;
import com.SistemaControlAsistencia.Asistencias.exception.ResourceNotFoundException;
import com.SistemaControlAsistencia.Asistencias.mappers.UserMapper;
import com.SistemaControlAsistencia.Asistencias.models.Role;
import com.SistemaControlAsistencia.Asistencias.models.UserEntity;
import com.SistemaControlAsistencia.Asistencias.models.UserRols;
import com.SistemaControlAsistencia.Asistencias.repository.IUserRoleRepository;
import com.SistemaControlAsistencia.Asistencias.repository.UserRepository;
import com.SistemaControlAsistencia.Asistencias.repository.IRoleRepository;

import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class IUserServiceImpl implements IUserService {

    private final UserRepository iUserRepository;
    private final UserMapper userMapper; 
    private final PasswordEncoder passwordEncoder;
    private final IRoleRepository roleRepository;          
    private final IUserRoleRepository userRolsRepository; 

    @Override
    @Transactional
    public UserResponseDto save(UserRequestDto UserRequestDto) {
        
        UserEntity userEntity = userMapper.toEntity(UserRequestDto);
        userEntity.setPassword(passwordEncoder.encode(UserRequestDto.getPassword()));
        
        Long idAdmin = UserRequestDto.getCreadoPorId();
        
        Optional.ofNullable(idAdmin).ifPresent(adminId -> {
            UserEntity adminEntity = iUserRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("El Admin con ID " + adminId + " no existe")); 
            userEntity.setCreadoPor(adminEntity);
        });

        UserEntity savedEntity = iUserRepository.save(userEntity);
        
        Long roleId = Optional.ofNullable(UserRequestDto.getRoleId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El ID del rol es obligatorio."));

        Role selectedRole = roleRepository.findById(roleId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, 
                "El Rol con ID " + roleId + " no fue encontrado."
            ));
            
        UserRols userRols = UserRols.builder()
            .user(savedEntity)
            .role(selectedRole)
            .build();
            
        userRolsRepository.save(userRols);
        
        UserEntity entityWithRoles = iUserRepository.findById(savedEntity.getIdUsuario())
            .orElseThrow(() -> new ResourceNotFoundException("Error al recargar usuario despues de asignar rol."));
            
        return userMapper.toDto(entityWithRoles);
    }

    @Override
    @Transactional
    public UserResponseDto update(Long id, UserRequestDto dto) {
        
        UserEntity existing = iUserRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No existe el IdUsuario: " + id));

        existing.setNombre(dto.getNombre());
        existing.setApellidoPaterno(dto.getApellidoPaterno());
        existing.setApellidoMaterno(dto.getApellidoMaterno());
        existing.setUsername(dto.getUsername()); 
        existing.setEstado(dto.getEstado());
        existing.setUpdatedAt(LocalDateTime.now());
        
        String nuevaContrasena = dto.getPassword(); 

        Optional.ofNullable(nuevaContrasena)
            .filter(pass -> !pass.isEmpty())
            .ifPresent(pass -> {
                boolean yaEstaHasheada = pass.startsWith("$2a$") || 
                                         pass.startsWith("$2b$") || 
                                         pass.startsWith("$2y$");

                if (!yaEstaHasheada) {
                    existing.setPassword(passwordEncoder.encode(pass));
                } else {
                    existing.setPassword(pass); 
                }
            });
        
        Long newRoleId = dto.getRoleId();

        Optional.ofNullable(newRoleId).ifPresent(roleId -> {
            Role newRole = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("El Rol con ID " + roleId + " no fue encontrado."));

            userRolsRepository.deleteByUser(existing); 
            
            if (existing.getUserRols() != null) {
                existing.getUserRols().clear();
            }
            UserRols newUserRole = UserRols.builder()
                .user(existing)
                .role(newRole)
                .build();
            userRolsRepository.save(newUserRole);
            Optional.ofNullable(existing.getUserRols()).ifPresent(roles -> roles.add(newUserRole));
        });
        
        UserEntity updatedEntity = iUserRepository.save(existing);
        return userMapper.toDto(updatedEntity);
    }
    
    @Override
    public UserResponseDto findById(Long id) {
        UserEntity existing = iUserRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No existe el IdUsuario"));
        return userMapper.toDto(existing);
    }

    @Override
    public UserResponseDto delete(Long id) {
        UserEntity existing = iUserRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No existe el IdUsuario"));
        iUserRepository.delete(existing);
        return userMapper.toDto(existing);

    }

    @Override
    public List<UserResponseDto> findAll() {
        List<UserEntity> entities = iUserRepository.findAll();
        return userMapper.toDtoList(entities);
    }

    @Override
    public UserResponseDto findByUsername(String username) {
        UserEntity existing = iUserRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("No existe el usuario: " + username));
            
        return userMapper.toDto(existing);
    }

    @Override
    public Optional<UserEntity> findEntityByUsername(String username) {
        return iUserRepository.findByUsername(username); 
    }

    @Override
    public boolean isCurrentUser(Long userId) {
        try {
            String currentUsername = SecurityContextHolder.getContext()
                                                        .getAuthentication()
                                                        .getName();
            
            UserResponseDto currentUserDetails = findByUsername(currentUsername); 
            
            return Optional.ofNullable(currentUserDetails)
                .map(UserResponseDto::getIdUsuario)
                .map(userInternalId -> userInternalId.equals(userId))
                .orElse(false);
            
        } catch (ResourceNotFoundException e) {
            log.warn("Usuario autenticado no encontrado en DB al verificar isCurrentUser.");
            return false;
        } catch (Exception e) {
             log.error("Error inesperado al verificar isCurrentUser", e);
             return false;
        }
    }

    @Override
    public Page<UserResponseDto> findAllPaged(Pageable pageable) {
        
        Page<UserEntity> entityPage = iUserRepository.findAllWithDetails(pageable);
        
        Page<UserResponseDto> dtoPage = entityPage.map(userMapper::toDto);
        
        return dtoPage;
    }
}