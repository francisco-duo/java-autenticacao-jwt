package com.projeto.autenticacao.dto;

import com.projeto.autenticacao.security.Role;

import java.time.LocalDateTime;

public record UsuarioResponseDTO(

    Long id,
    String nome,
    String email,
    Role role,
    boolean ativo,
    LocalDateTime dataCriacao

) {
    
}
