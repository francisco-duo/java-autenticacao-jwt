package com.projeto.autenticacao.service;

import com.projeto.autenticacao.dto.LoginRequestDTO;
import com.projeto.autenticacao.dto.LoginResponseDTO;
import com.projeto.autenticacao.security.JwtService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final long expiration;

    public AuthService(
        AuthenticationManager authenticationManager,
        JwtService jwtService,
        @Value("${api.security.jwt.expiration}") long expiration
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.expiration = expiration;
    }

    public LoginResponseDTO login(LoginRequestDTO dto) {

        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                dto.email(),
                dto.senha()
            )
        );

        String token = jwtService.generateToken(
            (org.springframework.security.core.userdetails.UserDetails)
                authentication.getPrincipal()
        );

        return new LoginResponseDTO(
            token,
            "Bearer",
            expiration
        );
    }
}
