package com.industria.sistema_almoxarifado.dto;

import com.industria.sistema_almoxarifado.model.Insumo;
import java.math.BigDecimal;

public record AlertaEstoqueResponseDTO(
        Integer insumoId,
        String nome,
        BigDecimal quantidadeAtual,
        BigDecimal estoqueMinimo,
        String situacao
) {
    public static AlertaEstoqueResponseDTO fromEntity(Insumo insumo) {
        return new AlertaEstoqueResponseDTO(
                insumo.getId(),
                insumo.getNome(),
                insumo.getQuantidadeAtual(),
                insumo.getEstoqueMinimo(),
                "CRITICO"
        );
    }
}