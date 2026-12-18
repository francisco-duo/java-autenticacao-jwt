package com.projeto.autenticacao.config;

import com.projeto.autenticacao.security.JwtAccessDeniedHandler;
import com.projeto.autenticacao.security.JwtAuthenticationEntryPoint;
import com.projeto.autenticacao.security.JwtAuthenticationFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration
@EnableMethodSecurity // Permite usar @PreAuthorize @PostAuthorize @Secured
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;
    private final JwtAccessDeniedHandler accessDeniedHandler;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            JwtAuthenticationEntryPoint authenticationEntryPoint,
            JwtAccessDeniedHandler accessDeniedHandler) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    // Define as regras de segurança
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // Desabilita CSRF para nossa API.
                .csrf(csrf -> csrf.disable())
                // Não utiliza sessões HTTP
                .sessionManagement(session -> session.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS))
                // Define as permissões das rotas
                .authorizeHttpRequests(auth -> auth
                        // Cadastro de usuário é publico
                        .requestMatchers(HttpMethod.POST, "/usuarios").permitAll()
                        // Login é público
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        // Atualizar o AccessToken
                        .requestMatchers(HttpMethod.POST, "/auth/refresh").permitAll()
                        // Página de erro do Spring: sem isso, qualquer erro (400, 404, 500)
                        // vira 401 ao ser encaminhado para /error
                        .requestMatchers("/error").permitAll()
                        // Todas as outras rotas exigem autenticação
                        .anyRequest().authenticated())

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    // Disponibiliza o mecanismo de autenticação
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }
}
