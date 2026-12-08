package com.industria.sistema_almoxarifado.dto;

import com.industria.sistema_almoxarifado.model.Setor;

public record SetorResponseDTO(
        Integer id,
        String nome,
        String descricao,
        Boolean ativo
) {
    public static SetorResponseDTO fromEntity(Setor setor) {
        return new SetorResponseDTO(
                setor.getId(),
                setor.getNome(),
                setor.getDescricao(),
                setor.getAtivo()
        );
    }
}