package com.industria.sistema_almoxarifado.dto;

import com.industria.sistema_almoxarifado.model.Usuario;

public record UsuarioResponseDTO(
        Integer id,
        String nome,
        String login,
        Boolean ativo
) {
    public static UsuarioResponseDTO fromEntity(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getLogin(),
                usuario.getAtivo()
        );
    }
}