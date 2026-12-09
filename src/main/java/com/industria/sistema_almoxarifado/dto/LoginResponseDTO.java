package com.industria.sistema_almoxarifado.dto;

public record LoginResponseDTO(
        String token,
        String tipo,
        long expiresIn,
        UsuarioResponseDTO usuario
) {}