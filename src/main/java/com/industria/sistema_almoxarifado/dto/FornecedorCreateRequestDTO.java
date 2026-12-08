package com.industria.sistema_almoxarifado.dto;

import jakarta.validation.constraints.NotBlank;

public record FornecedorCreateRequestDTO(
        @NotBlank(message = "O nome do fornecedor é obrigatório.")
        String nome,

        @NotBlank(message = "O CNPJ do fornecedor é obrigatório.")
        String cnpj,

        String telefone
) {}