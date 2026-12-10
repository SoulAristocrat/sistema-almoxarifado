package com.industria.sistema_almoxarifado.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.OffsetDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // esse e o formato JSON pedido no contrato
    public record ErroResponse(
            int status,
            String mensagem,
            OffsetDateTime timestamp
    ) {}


    // 400 bad request, validação de entrada e de parametros que tao invalidos
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResponse> tratarArgumentoInvalido(IllegalArgumentException ex) {
        ErroResponse corpo = new ErroResponse(
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                OffsetDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corpo);
    }

    // 400 Bad Request: falhas nas anotações @Valid dos DTOs
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> tratarValidacaoDto(MethodArgumentNotValidException ex) {
        String mensagem = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(erro -> erro.getDefaultMessage())
                .orElse("Dados de entrada inválidos.");

        ErroResponse corpo = new ErroResponse(
                HttpStatus.BAD_REQUEST.value(),
                mensagem,
                OffsetDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corpo);
    }

    // 400 Bad Request: JSON MAL INFORMADO OU O ENUM TA ERRADO
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> tratarJsonInvalido(HttpMessageNotReadableException ex) {
        ErroResponse corpo = new ErroResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Verifique a sintaxe do JSON enviado ou os valores permitidos.",
                OffsetDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corpo);
    }

    // 400 Bad Request: os tipos invalidos, por ex a data ou o enum ta errado/ esquisito
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tratarParametroInvalido(MethodArgumentTypeMismatchException ex) {
        ErroResponse corpo = new ErroResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Parâmetro inválido: " + ex.getName(),
                OffsetDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corpo);
    }

    // 404 Not Found: num encontrou pelo ID
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
        ErroResponse corpo = new ErroResponse(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage(),
                OffsetDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(corpo);
    }

    // 409 Conflict: duplicado ou o estoque n e suficiente
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErroResponse> tratarEstadoInvalido(IllegalStateException ex) {
        ErroResponse corpo = new ErroResponse(
                HttpStatus.CONFLICT.value(),
                ex.getMessage(),
                OffsetDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(corpo);
    }

    // 500 Internal Server Error: falha inesperada
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> tratarErroInterno(Exception ex) {
        ErroResponse corpo = new ErroResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Erro interno do servidor",
                OffsetDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(corpo);
    }
}