package com.projeto.autenticacao.dto;

public record LoginResponseDTO(

    String accessToken,
    String refreshToken,
    String tipo,
    long expiracao
) {
    
}
