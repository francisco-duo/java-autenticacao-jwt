package com.projeto.autenticacao.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration 
public class SecurityConfig {
    
    @Bean 
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            // Desabilita CSRF para nossa API.
            .csrf(csrf -> csrf.disable())
            // Não utiliza sessões HTTP
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )
            // Define as permissões das rotas
            .authorizeHttpRequests(auth -> auth
                // Cadastro de usuário é publico
                .requestMatchers(
                    HttpMethod.POST,
                    "/usuarios"
                ).permitAll()
                // Todas as outras rotas exigem autenticação
                .anyRequest().authenticated()
            )
            .build();
    }
}
