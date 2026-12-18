package com.projeto.autenticacao.controller;

import com.projeto.autenticacao.dto.LoginRequestDTO;
import com.projeto.autenticacao.dto.LoginResponseDTO;
import com.projeto.autenticacao.dto.RefreshTokenRequestDTO;
import com.projeto.autenticacao.service.AuthService;
import com.projeto.autenticacao.service.RefreshTokenService;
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
    private final RefreshTokenService refreshTokenService;

    public AuthController(AuthService authService, RevogacaoTokenService revogacaoTokenService,
            RefreshTokenService refreshTokenService) {
        this.authService = authService;
        this.revogacaoTokenService = revogacaoTokenService;
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public LoginResponseDTO login(@Valid @RequestBody LoginRequestDTO dto) {
        return authService.login(dto);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @Valid @RequestBody RefreshTokenRequestDTO dto) {

        String accessToken = authorization.substring(7);

        revogacaoTokenService.revogarToken(accessToken);

        refreshTokenService.revogar(dto.refreshToken());

        return ResponseEntity.ok(
                Map.of("mensagem", "Logout realizado com sucesso."));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDTO> renovarToken(@Valid @RequestBody RefreshTokenRequestDTO dto) {
        return ResponseEntity.ok(
                authService.renovarAccessToken(dto.refreshToken()));
    }
}
