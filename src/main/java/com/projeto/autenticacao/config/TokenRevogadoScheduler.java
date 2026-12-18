package com.projeto.autenticacao.config;

import com.projeto.autenticacao.service.RevogacaoTokenService;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TokenRevogadoScheduler {
    
    private final RevogacaoTokenService service;

    public TokenRevogadoScheduler(RevogacaoTokenService service) {
        this.service = service;
    }

    @Scheduled(fixedRate = 3600000)
    public void limparTokensExpirados() {
        service.limparTokensExpirados();
    }
}
