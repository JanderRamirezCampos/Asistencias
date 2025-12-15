package com.SistemaControlAsistencia.Asistencias.service.impl;


import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.SistemaControlAsistencia.Asistencias.models.UserEntity;
import com.SistemaControlAsistencia.Asistencias.repository.UserRepository;
import com.SistemaControlAsistencia.Asistencias.repository.IUserRoleRepository;



@Service
public class UserServiceImpl implements  UserDetailsService {


    private final UserRepository userRepository;
    private final IUserRoleRepository userRoleRepository;

    public UserServiceImpl(UserRepository userRepository, IUserRoleRepository userRoleRepository) {
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        UserEntity user = userRepository.getByUserName(username)
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
        var userRols = userRoleRepository.getRolesByUser(user.getIdUsuario());
        return new UserDetailsImpl(user, userRols);

    }



}
