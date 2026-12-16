package com.projeto.autenticacao.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// DTO para os dados recebidos pelo endpoint
public record LoginRequestDTO(

    @NotBlank(message = "Email obrigatório.")
    @Email(message = "Informa um email válido.")
    String email,

    @NotBlank(message = "Senha é obrigatória.")
    String senha

) {}
