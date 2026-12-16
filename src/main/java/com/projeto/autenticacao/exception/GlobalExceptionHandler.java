package com.projeto.autenticacao.exception;

import com.projeto.autenticacao.dto.ErroResponseDTO;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErroResponseDTO> tratarCredenciaisInvalidas(
            BadCredentialsException exception,
            HttpServletRequest request) {
        return criarResposta(
                HttpStatus.UNAUTHORIZED,
                "Não autorizado",
                "Email ou senha inválidos.",
                request);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ErroResponseDTO> tratarUsuarioDesativado(
            DisabledException exception,
            HttpServletRequest request) {
        return criarResposta(
                HttpStatus.UNAUTHORIZED,
                "Não autorizado",
                "Esta conta está desativada.",
                request);
    }

    private ResponseEntity<ErroResponseDTO> criarResposta(
            HttpStatus status,
            String erro,
            String mensagem,
            HttpServletRequest request) {
        ErroResponseDTO resposta = new ErroResponseDTO(
                status.value(),
                erro,
                mensagem,
                request.getRequestURI(),
                LocalDateTime.now());

        return ResponseEntity
                .status(status)
                .body(resposta);
    }
}