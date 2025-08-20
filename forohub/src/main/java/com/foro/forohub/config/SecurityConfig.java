package com.foro.forohub.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Deshabilita CSRF para pruebas con Postman
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().authenticated() // Todas las rutas requieren autenticación
                )
                .httpBasic(Customizer.withDefaults()); // Autenticación básica con el usuario fijo

        return http.build();
    }
}

