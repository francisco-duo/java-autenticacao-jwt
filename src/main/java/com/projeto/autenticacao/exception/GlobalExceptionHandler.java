package com.projeto.autenticacao.exception;

import com.projeto.autenticacao.dto.ErroResponseDTO;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;

import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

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

    @ExceptionHandler(RefreshTokenInvalidoException.class)
    public ResponseEntity<ErroResponseDTO> tratarRefreshTokenInvalido(
            RefreshTokenInvalidoException exception,
            HttpServletRequest request) {
        return criarResposta(HttpStatus.UNAUTHORIZED, "Não autorizado", exception.getMessage(), request);
    }

    // @PreAuthorize lança AccessDeniedException dentro do controller:
    // precisa virar 403 aqui, senão cairia no tratamento genérico (500)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErroResponseDTO> tratarAcessoNegado(
            AccessDeniedException exception,
            HttpServletRequest request) {
        return criarResposta(
                HttpStatus.FORBIDDEN,
                "Acesso negado",
                "Você não possui permissão para executar esta operação.",
                request);
    }

    @ExceptionHandler({ ProdutoNaoEncontradoException.class, UsuarioNaoEncontradoException.class })
    public ResponseEntity<ErroResponseDTO> tratarNaoEncontrado(
            RuntimeException exception,
            HttpServletRequest request) {
        return criarResposta(HttpStatus.NOT_FOUND, "Não encontrado", exception.getMessage(), request);
    }

    @ExceptionHandler(EmailJaCadastradoException.class)
    public ResponseEntity<ErroResponseDTO> tratarEmailJaCadastrado(
            EmailJaCadastradoException exception,
            HttpServletRequest request) {
        return criarResposta(HttpStatus.CONFLICT, "Conflito", exception.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponseDTO> tratarValidacao(
            MethodArgumentNotValidException exception,
            HttpServletRequest request) {
        String mensagem = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return criarResposta(HttpStatus.BAD_REQUEST, "Requisição inválida", mensagem, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponseDTO> tratarCorpoInvalido(
            HttpMessageNotReadableException exception,
            HttpServletRequest request) {
        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Requisição inválida",
                "Corpo da requisição ausente ou com formato inválido.",
                request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponseDTO> tratarTipoInvalido(
            MethodArgumentTypeMismatchException exception,
            HttpServletRequest request) {
        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Requisição inválida",
                "Valor inválido para o parâmetro '" + exception.getName() + "'.",
                request);
    }

    // Valores que o banco rejeita (tamanho de coluna, precisão numérica, unicidade)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponseDTO> tratarIntegridade(
            DataIntegrityViolationException exception,
            HttpServletRequest request) {
        log.warn("Violação de integridade em {}: {}", request.getRequestURI(), exception.getMostSpecificCause().getMessage());
        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Requisição inválida",
                "Os dados enviados violam as restrições do banco de dados.",
                request);
    }

    // Exceções do próprio Spring MVC já sabem seu status (404 rota inexistente, 405, 415...)
    // Qualquer outra coisa vira 500 sem expor detalhes internos ao cliente
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponseDTO> tratarGenerico(
            Exception exception,
            HttpServletRequest request) {
        if (exception instanceof ErrorResponse errorResponse) {
            HttpStatusCode status = errorResponse.getStatusCode();
            HttpStatus httpStatus = HttpStatus.resolve(status.value());
            String erro = httpStatus != null ? httpStatus.getReasonPhrase() : "Erro";
            return criarResposta(status, erro, errorResponse.getBody().getDetail(), request);
        }

        log.error("Erro inesperado em {}", request.getRequestURI(), exception);
        return criarResposta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno",
                "Ocorreu um erro inesperado.",
                request);
    }

    private ResponseEntity<ErroResponseDTO> criarResposta(
            HttpStatusCode status,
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
