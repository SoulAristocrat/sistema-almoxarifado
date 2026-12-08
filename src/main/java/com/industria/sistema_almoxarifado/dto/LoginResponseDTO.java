package com.industria.sistema_almoxarifado.dto;

public record LoginResponseDTO(
        String token,
        String tipo,
        long expiraEm
) {
    public LoginResponseDTO(String token, long expiraEm) {
        this(token, "Bearer", expiraEm);
    }
}