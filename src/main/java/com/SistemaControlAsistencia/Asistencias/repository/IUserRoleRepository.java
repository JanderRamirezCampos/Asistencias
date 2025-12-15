package com.SistemaControlAsistencia.Asistencias.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.SistemaControlAsistencia.Asistencias.models.UserEntity;
import com.SistemaControlAsistencia.Asistencias.models.UserRols;

@Repository
public interface IUserRoleRepository extends JpaRepository<UserRols, Long> {

    @Query("SELECT ur FROM UserRols ur WHERE ur.user.id = :userId")
    List<UserRols> getRolesByUser(@Param("userId") Long userId);
    Optional<UserRols> findByUser(UserEntity user);

    @Modifying 
    @Query("DELETE FROM UserRols ur WHERE ur.user = :user")
    void deleteByUser(@Param("user") UserEntity user);
}
