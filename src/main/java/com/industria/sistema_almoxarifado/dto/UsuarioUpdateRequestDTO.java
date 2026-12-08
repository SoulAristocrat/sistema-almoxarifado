package com.industria.sistema_almoxarifado.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UsuarioUpdateRequestDTO(
        @NotBlank(message = "O nome é obrigatório.")
        String nome,

        @NotBlank(message = "O login é obrigatório.")
        String login,

        @NotNull(message = "O campo ativo é obrigatório.")
        Boolean ativo
) {}