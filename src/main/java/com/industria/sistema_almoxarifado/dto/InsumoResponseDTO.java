package com.industria.sistema_almoxarifado.dto;

import com.industria.sistema_almoxarifado.model.Insumo;
import java.math.BigDecimal;

public record InsumoResponseDTO(
        Integer id,
        String nome,
        String unidadeMedida,
        BigDecimal quantidadeAtual,
        BigDecimal estoqueMinimo,
        Integer fornecedorId,
        Boolean ativo
) {
    public static InsumoResponseDTO fromEntity(Insumo insumo) {
        return new InsumoResponseDTO(
                insumo.getId(),
                insumo.getNome(),
                insumo.getUnidadeMedida(),
                insumo.getQuantidadeAtual(),
                insumo.getEstoqueMinimo(),
                insumo.getFornecedor() != null ? insumo.getFornecedor().getId() : null,
                insumo.getAtivo()
        );
    }
}