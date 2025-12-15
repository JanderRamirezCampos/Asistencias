package com.SistemaControlAsistencia.Asistencias;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class AsistenciasApplication {

	public static void main(String[] args) {
		SpringApplication.run(AsistenciasApplication.class, args);
	}
	@Bean
    public CommandLineRunner createHash(PasswordEncoder passwordEncoder) {
        return args -> {
            System.out.println(" HASH VÁLIDO PARA '123456':");
            System.out.println(passwordEncoder.encode("123456")); 
        };
    }

}
