package com.SistemaControlAsistencia.Asistencias.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.SistemaControlAsistencia.Asistencias.models.Role;
@Repository
public interface IRoleRepository extends JpaRepository<Role, Long> {

}
