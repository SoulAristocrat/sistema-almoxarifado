package com.industria.sistema_almoxarifado.dto;

import com.industria.sistema_almoxarifado.model.Fornecedor;

public record FornecedorResponseDTO(
        Integer id,
        String nome,
        String cnpj,
        String telefone,
        Boolean ativo
) {
    public static FornecedorResponseDTO fromEntity(Fornecedor fornecedor) {
        return new FornecedorResponseDTO(
                fornecedor.getId(),
                fornecedor.getNome(),
                fornecedor.getCnpj(),
                fornecedor.getTelefone(),
                fornecedor.getAtivo()
        );
    }
}