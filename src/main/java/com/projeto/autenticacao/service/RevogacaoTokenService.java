package com.projeto.autenticacao.service;

import com.projeto.autenticacao.model.TokenRevogado;
import com.projeto.autenticacao.repository.TokenRevogadoRepository;
import com.projeto.autenticacao.security.JwtService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class RevogacaoTokenService {
    
    private final TokenRevogadoRepository  repository;
    private final JwtService jwtService;

    public RevogacaoTokenService(TokenRevogadoRepository repository, JwtService jwtService) {
        this.repository = repository;
        this.jwtService = jwtService;
    }

    @Transactional
    public void revogarToken(String Token) {

        String jti = jwtService.extractJti(Token);

        if (repository.existsByJti(jti)) {
            return;
        }

        Instant expiracao = jwtService
            .extractExpiration(Token)
            .toInstant();
        
        TokenRevogado tokenRevogado = new TokenRevogado(jti, expiracao);

        repository.save(tokenRevogado);
    }

    public boolean estaRevogado(String jti) {
        return repository.existsByJti(jti);
    }

    @Transactional
    public void limparTokensExpirados() {
        repository.deleteByExpiraEmBefore(Instant.now());
    }
}
