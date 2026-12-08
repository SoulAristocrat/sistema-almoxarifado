package com.industria.sistema_almoxarifado.dto;

import com.industria.sistema_almoxarifado.enums.TipoMovimentacao;
import com.industria.sistema_almoxarifado.model.Movimentacao;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public record MovimentacaoResponseDTO(
        Integer id,
        Integer insumoId,
        TipoMovimentacao tipo,
        BigDecimal quantidade,
        Integer setorId,
        Integer usuarioId,
        LocalDate dataMovimentacao,
        OffsetDateTime dataRegistro,
        String lote,
        LocalDate validade,
        BigDecimal saldoAnterior,
        BigDecimal saldoAtual
) {
    public static MovimentacaoResponseDTO fromEntity(Movimentacao mov) {
        return new MovimentacaoResponseDTO(
                mov.getId(),
                mov.getInsumo() != null ? mov.getInsumo().getId() : null,
                mov.getTipo(),
                mov.getQuantidade(),
                mov.getSetor() != null ? mov.getSetor().getId() : null,
                mov.getUsuario() != null ? mov.getUsuario().getId() : null,
                mov.getDataMovimentacao(),
                mov.getDataRegistro(),
                mov.getLote(),
                mov.getValidade(),
                mov.getSaldoAnterior(),
                mov.getSaldoAtual()
        );
    }
}