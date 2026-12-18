package com.projeto.autenticacao.controller;

import com.projeto.autenticacao.dto.LoginRequestDTO;
import com.projeto.autenticacao.dto.LoginResponseDTO;
import com.projeto.autenticacao.service.AuthService;
import com.projeto.autenticacao.service.RevogacaoTokenService;

import jakarta.validation.Valid;

import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    private final AuthService authService;
    private final RevogacaoTokenService revogacaoTokenService;

    public AuthController(AuthService authService, RevogacaoTokenService revogacaoTokenService) {
        this.authService = authService;
        this.revogacaoTokenService = revogacaoTokenService;
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public LoginResponseDTO login(@Valid @RequestBody LoginRequestDTO dto) {
        return authService.login(dto);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
        @RequestHeader(HttpHeaders.AUTHORIZATION) String autorization) {
            
            String token = autorization.substring(7);

            revogacaoTokenService.revogarToken(token);

            return ResponseEntity.ok(
                Map.of("mensagem", "Logout realizado com sucesso.")
            );
        }
}
