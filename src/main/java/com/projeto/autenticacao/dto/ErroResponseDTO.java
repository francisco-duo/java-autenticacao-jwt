package com.projeto.autenticacao.dto;

import java.time.LocalDateTime;

public record ErroResponseDTO(
    int status,
    String erro,
    String mensagem,
    String caminho,
    LocalDateTime dataHora
) {
    
}
