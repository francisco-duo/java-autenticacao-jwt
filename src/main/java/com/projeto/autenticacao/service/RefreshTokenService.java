package com.projeto.autenticacao.service;

import com.projeto.autenticacao.exception.RefreshTokenInvalidoException;
import com.projeto.autenticacao.model.RefreshToken;
import com.projeto.autenticacao.model.Usuario;
import com.projeto.autenticacao.repository.RefreshTokenRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository repository;
    private final long expiration;

    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
            RefreshTokenRepository repository,
            @Value("${api.security.refresh.expiration}") long expiration) {
        this.repository = repository;
        this.expiration = expiration;
    }

    @Transactional
    public String criar(Usuario usuario) {

        // Gera um token aleatório
        // Gera 64 bytes aleatórios
        byte[] bytes = new byte[64];
        secureRandom.nextBytes(bytes);

        // Converte para texto
        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        // Gera o hash do token, pois o banco recebe apenas o hash do token
        String tokenHash = gerarHash(token);

        RefreshToken refreshToken = new RefreshToken(
                tokenHash,
                usuario,
                Instant.now().plusMillis(expiration));

        repository.save(refreshToken);

        return token;
    }

    @Transactional(readOnly = true)
    public Usuario validar(String token) {

        String tokenHash = gerarHash(token);

        RefreshToken refreshToken = repository
                .findByTokenHash(tokenHash)
                .orElseThrow(() -> new RefreshTokenInvalidoException("Refresh Token inválido."));

        //  Valida se o token está revogado
        if (refreshToken.isRevogado()) {
            throw new RefreshTokenInvalidoException("Refresh Token revogado.");
        }

        // Valida se o token já expirou
        if (refreshToken.getExpiraEm().isBefore(Instant.now())) {
            throw new RefreshTokenInvalidoException("Refresh Token expirado.");
        }

        // Valida a conta, se o usuário está ativo
        if (!refreshToken.getUsuario().isAtivo()) {
            throw new RefreshTokenInvalidoException("Usuário desativado.");
        }

        return refreshToken.getUsuario();
    }

    private String gerarHash(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return java.util.HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("Não foi possível gerar o hash do token.", exception);
        }
    }

    @Transactional
    public void revogar(String token) {

        String tokenHash = gerarHash(token);

        repository.findByTokenHash(tokenHash)
            .ifPresent(refreshToken ->
                refreshToken.setRevogado(true)
            );
    }
}
