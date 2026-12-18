package com.projeto.autenticacao.repository;

import com.projeto.autenticacao.model.TokenRevogado;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

public interface TokenRevogadoRepository extends JpaRepository<TokenRevogado, Long> {
    
    boolean existsByJti(String jti);  // Verifica se um token foi revogado.

    long deleteByExpiraEmBefore(Instant data);  // Remove registros de tokens que já espiraram
}
