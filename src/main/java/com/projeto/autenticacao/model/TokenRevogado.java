package com.projeto.autenticacao.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "tokens_revogados")
public class TokenRevogado {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String jti;

    @Column(nullable = false)
    private Instant expiraEm;

    public TokenRevogado() {}

    public TokenRevogado(String jti, Instant expiraEm) {
        this.jti = jti;
        this.expiraEm = expiraEm;
    }

    public Long getId() {
        return id;
    }

    public String getJti() {
        return jti;
    }

    public Instant getExpiraEm() {
        return expiraEm;
    }
}
