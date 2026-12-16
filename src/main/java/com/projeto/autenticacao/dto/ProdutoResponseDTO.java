package com.projeto.autenticacao.dto;

import java.math.BigDecimal;

public record ProdutoResponseDTO(

    Long id,
    String nome,
    BigDecimal preco,
    String descricao,
    Integer quantidade

) {
}
