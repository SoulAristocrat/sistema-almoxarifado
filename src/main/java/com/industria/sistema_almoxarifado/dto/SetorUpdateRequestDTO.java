package com.industria.sistema_almoxarifado.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SetorUpdateRequestDTO(
        @NotBlank(message = "O nome do setor é obrigatório.")
        String nome,

        @NotBlank(message = "A descrição do setor é obrigatória.")
        String descricao,

        @NotNull(message = "O campo ativo é obrigatório.")
        Boolean ativo
) {}