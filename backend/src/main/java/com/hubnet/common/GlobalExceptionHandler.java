package com.hubnet.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroApiResponse> handleValidacao(MethodArgumentNotValidException ex) {
        Map<String, String> erros = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            erros.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return ResponseEntity.badRequest()
                .body(ErroApiResponse.validacao("Revise os campos informados.", erros));
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroApiResponse> handleRegraNegocio(RegraNegocioException ex) {
        return ResponseEntity.badRequest().body(ErroApiResponse.simples(ex.getMessage()));
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroApiResponse> handleNaoEncontrado(RecursoNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErroApiResponse.simples(ex.getMessage()));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErroApiResponse> handleCredenciaisInvalidas() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErroApiResponse.simples("E-mail ou senha inválidos."));
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ErroApiResponse> handleUsuarioInativo() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ErroApiResponse.simples("Este usuário está inativo. Fale com o administrador."));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErroApiResponse> handleAcessoNegado() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ErroApiResponse.simples("Você não tem permissão para realizar esta ação."));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroApiResponse> handleJsonInvalido() {
        return ResponseEntity.badRequest()
                .body(ErroApiResponse.simples("Formato de dados inválido na requisição."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroApiResponse> handleErroInesperado() {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErroApiResponse.simples("Ocorreu um erro interno no servidor."));
    }
}
