package com.projeto.autenticacao.exception;

// Refresh Token inexistente, revogado, expirado ou de usuário desativado
public class RefreshTokenInvalidoException extends RuntimeException {

    public RefreshTokenInvalidoException(String mensagem) {
        super(mensagem);
    }
}
