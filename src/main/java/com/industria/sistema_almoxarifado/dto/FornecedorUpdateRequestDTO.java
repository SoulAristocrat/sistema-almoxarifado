package com.industria.sistema_almoxarifado.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record FornecedorUpdateRequestDTO(
        @NotBlank(message = "O nome do fornecedor é obrigatório.")
        String nome,

        @NotBlank(message = "O CNPJ do fornecedor é obrigatório.")
        String cnpj,

        String telefone,

        @NotNull(message = "O campo ativo é obrigatório.")
        Boolean ativo
) {}