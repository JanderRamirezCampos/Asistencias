package com.SistemaControlAsistencia.Asistencias.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.SistemaControlAsistencia.Asistencias.models.UserEntity;

public interface UserRepository extends JpaRepository<UserEntity, Long>   {
    @Query("SELECT u FROM UserEntity u WHERE u.username = :username")
    Optional<UserEntity> getByUserName(@Param("username") String username);
    Optional<UserEntity> findByUsername(String username);

    @Query(value = "SELECT u FROM UserEntity u LEFT JOIN FETCH u.userRols ur LEFT JOIN FETCH u.creadoPor WHERE u.idUsuario IS NOT NULL", 
           countQuery = "SELECT COUNT(u) FROM UserEntity u")
    Page<UserEntity> findAllWithDetails(Pageable pageable);
}

