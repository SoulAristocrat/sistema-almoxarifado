package com.industria.sistema_almoxarifado.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.time.OffsetDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Formato padronizado do JSON de erro que o Postman vai receber
    public record ErroResponse(
            OffsetDateTime timestamp,
            int status,
            String erro,
            String mensagem
    ) {}

    // 400 Bad Request: campos obrigatórios vazios, IDs não encontrados, CNPJ inválido, duplicidades
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResponse> tratarArgumentoInvalido(IllegalArgumentException ex) {
        ErroResponse corpo = new ErroResponse(
                OffsetDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Requisição inválida",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corpo);
    }

    // 409 Conflict: estoque insuficiente, tentar movimentar insumo/usuário/setor inativo
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErroResponse> tratarEstadoInvalido(IllegalStateException ex) {
        ErroResponse corpo = new ErroResponse(
                OffsetDateTime.now(),
                HttpStatus.CONFLICT.value(),
                "Conflito de regra de negócio",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(corpo);
    }

    // 400 Bad Request: JSON malformado ou valor inválido no Enum (ex: "tipo": "DEVOLUCAO")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> tratarJsonInvalido(HttpMessageNotReadableException ex) {
        ErroResponse corpo = new ErroResponse(
                OffsetDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Erro na leitura do JSON",
                "Verifique a sintaxe do JSON enviado ou os valores permitidos (ex: 'ENTRADA' ou 'SAIDA')."
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corpo);
    }
    // 400 Bad Request: falhas nas anotações @Valid dos DTOs (@NotBlank, @NotNull, @Size, @Positive)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> tratarValidacaoDto(MethodArgumentNotValidException ex) {
        String mensagem = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(erro -> erro.getDefaultMessage())
                .orElse("Dados de entrada inválidos.");

        ErroResponse corpo = new ErroResponse(
                OffsetDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Erro de validação",
                mensagem
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corpo);
    }
}