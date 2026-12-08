package com.industria.sistema_almoxarifado.dto;

import jakarta.validation.constraints.NotBlank;

public record SetorCreateRequestDTO(
        @NotBlank(message = "O nome do setor é obrigatório.")
        String nome,

        @NotBlank(message = "A descrição do setor é obrigatória.")
        String descricao
) {}