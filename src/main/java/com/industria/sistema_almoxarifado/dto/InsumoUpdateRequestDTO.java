package com.industria.sistema_almoxarifado.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record InsumoUpdateRequestDTO(
        @NotBlank(message = "O nome do insumo é obrigatório.")
        String nome,

        @NotBlank(message = "A unidade de medida é obrigatória.")
        String unidadeMedida,

        @NotNull(message = "O estoque mínimo é obrigatório.")
        @PositiveOrZero(message = "O estoque mínimo não pode ser negativo.")
        BigDecimal estoqueMinimo,

        @NotNull(message = "O fornecedorId é obrigatório.")
        Integer fornecedorId,

        @NotNull(message = "O campo ativo é obrigatório.")
        Boolean ativo
) {}