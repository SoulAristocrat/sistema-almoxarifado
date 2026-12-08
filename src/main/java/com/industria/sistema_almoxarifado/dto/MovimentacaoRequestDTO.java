package com.industria.sistema_almoxarifado.dto;

import com.industria.sistema_almoxarifado.enums.TipoMovimentacao;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public record MovimentacaoRequestDTO(
        @NotNull(message = "O insumoId é obrigatório.")
        Integer insumoId,

        @NotNull(message = "O tipo de movimentação é obrigatório.")
        TipoMovimentacao tipo,

        @NotNull(message = "A quantidade é obrigatória.")
        @Positive(message = "A quantidade deve ser maior que zero.")
        BigDecimal quantidade,

        Integer setorId,
        LocalDate dataMovimentacao,
        String lote,
        LocalDate validade
) {}