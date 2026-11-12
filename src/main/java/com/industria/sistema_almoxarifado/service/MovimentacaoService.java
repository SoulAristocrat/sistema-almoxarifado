package com.industria.sistema_almoxarifado.service;

import com.industria.sistema_almoxarifado.model.Insumo;
import com.industria.sistema_almoxarifado.model.Movimentacao;
import com.industria.sistema_almoxarifado.repository.InsumoRepository;
import com.industria.sistema_almoxarifado.repository.MovimentacaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class MovimentacaoService {

    @Autowired
    private MovimentacaoRepository movimentacaoRepository;

    @Autowired
    private InsumoRepository insumoRepository;

    @Transactional
    public Movimentacao registrarMovimentacao(Movimentacao movimentacao) {

        // 1. Validação de quantidade informada nos dados
        if (movimentacao.getQuantidade() == null || movimentacao.getQuantidade().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("A quantidade movimentada deve ser maior que zero.");
        }

        // 2. Validação da presença do Insumo
        if (movimentacao.getInsumo() == null || movimentacao.getInsumo().getId() == null) {
            throw new IllegalArgumentException("O insumo deve ser informado corretamente.");
        }

        Insumo insumo = insumoRepository.findById(movimentacao.getInsumo().getId())
                .orElseThrow(() -> new IllegalArgumentException("Insumo não encontrado com o ID fornecido."));

        BigDecimal saldoAnterior = insumo.getQuantidadeAtual();
        if (saldoAnterior == null) {
            saldoAnterior = BigDecimal.ZERO;
        }

        BigDecimal quantidade = movimentacao.getQuantidade();
        BigDecimal saldoAtual;

        if ("ENTRADA".equalsIgnoreCase(movimentacao.getTipo())) {

            saldoAtual = saldoAnterior.add(quantidade);

        } else if ("SAIDA".equalsIgnoreCase(movimentacao.getTipo())) {

            // Regra de Negócio: Impedimento de estoque negativo
            if (saldoAnterior.compareTo(quantidade) < 0) {
                throw new IllegalStateException(
                        String.format("Estoque insuficiente! Saldo atual: %s, Quantidade solicitada: %s",
                                saldoAnterior, quantidade)
                );
            }

            saldoAtual = saldoAnterior.subtract(quantidade);

        } else {
            throw new IllegalArgumentException("Tipo de movimentação inválido. Utilize 'ENTRADA' ou 'SAIDA'.");
        }

        // 6. Atualização do saldo no Insumo
        insumo.setQuantidadeAtual(saldoAtual);
        insumoRepository.save(insumo);

        // 7. Preenchimento automático dos dados do registro da Movimentação
        movimentacao.setInsumo(insumo);
        movimentacao.setSaldoAnterior(saldoAnterior);
        movimentacao.setSaldoAtual(saldoAtual);

        // Define a data da movimentação para a data atual caso não tenha sido informada corretamente
        if (movimentacao.getDataMovimentacao() == null) {
            movimentacao.setDataMovimentacao(LocalDate.now());
        }

        // Define a data do registro do sistema com o fuso horário atual sem deixar erros
        movimentacao.setDataRegistro(OffsetDateTime.now());

        // 8. Persistência do registro de movimentação no banco
        return movimentacaoRepository.save(movimentacao);
    }

    public List<Movimentacao> listarTodas() {
        return movimentacaoRepository.findAll();
    }

    public List<Movimentacao> buscarPorInsumo(Integer insumoId) {
        return movimentacaoRepository.findByInsumoId(insumoId);
    }
}