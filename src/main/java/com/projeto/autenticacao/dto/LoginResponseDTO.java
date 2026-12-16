package com.projeto.autenticacao.dto;

public record LoginResponseDTO(

    String token,
    String tipo,
    long expiracao

) {
    
}
