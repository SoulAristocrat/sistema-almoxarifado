package com.industria.sistema_almoxarifado.service;

import com.industria.sistema_almoxarifado.enums.TipoMovimentacao;
import com.industria.sistema_almoxarifado.model.Insumo;
import com.industria.sistema_almoxarifado.model.Movimentacao;
import com.industria.sistema_almoxarifado.model.Setor;
import com.industria.sistema_almoxarifado.model.Usuario;
import com.industria.sistema_almoxarifado.repository.InsumoRepository;
import com.industria.sistema_almoxarifado.repository.MovimentacaoRepository;
import com.industria.sistema_almoxarifado.repository.SetorRepository;
import com.industria.sistema_almoxarifado.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class MovimentacaoService {

    private final MovimentacaoRepository movimentacaoRepository;
    private final InsumoRepository insumoRepository;
    private final SetorRepository setorRepository;
    private final UsuarioRepository usuarioRepository;

    public MovimentacaoService(MovimentacaoRepository movimentacaoRepository,
                               InsumoRepository insumoRepository,
                               SetorRepository setorRepository,
                               UsuarioRepository usuarioRepository) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.insumoRepository = insumoRepository;
        this.setorRepository = setorRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Movimentacao registrarMovimentacao(Movimentacao movimentacao) {

        // 1. Validação de quantidade e tipo
        if (movimentacao.getQuantidade() == null || movimentacao.getQuantidade().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("A quantidade movimentada deve ser maior que zero.");
        }

        if (movimentacao.getTipo() == null) {
            throw new IllegalArgumentException("O tipo de movimentação é obrigatório ('ENTRADA' ou 'SAIDA').");
        }

        // 2. Validação da presença do Insumo e Usuário
        if (movimentacao.getInsumo() == null || movimentacao.getInsumo().getId() == null) {
            throw new IllegalArgumentException("O insumo deve ser informado corretamente.");
        }

        if (movimentacao.getUsuario() == null || movimentacao.getUsuario().getId() == null) {
            throw new IllegalArgumentException("O usuário responsável deve ser informado.");
        }

        // 3. Busca e validação de status do Insumo e Usuário
        Insumo insumo = insumoRepository.buscarPorIdComLock(movimentacao.getInsumo().getId())
                .orElseThrow(() -> new IllegalArgumentException("Insumo não encontrado com o ID fornecido."));

        if (Boolean.FALSE.equals(insumo.getAtivo())) {
            throw new IllegalStateException("Não é possível movimentar um insumo inativo.");
        }

        Usuario usuario = usuarioRepository.findById(movimentacao.getUsuario().getId())
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        if (Boolean.FALSE.equals(usuario.getAtivo())) {
            throw new IllegalStateException("Usuário inativo não pode registrar movimentações.");
        }

        // 4. Cálculo de saldo conforme o tipo da movimentação
        BigDecimal saldoAnterior = insumo.getQuantidadeAtual() != null
                ? insumo.getQuantidadeAtual()
                : BigDecimal.ZERO;

        BigDecimal quantidade = movimentacao.getQuantidade();
        BigDecimal saldoAtual;

        if (movimentacao.getTipo() == TipoMovimentacao.ENTRADA) {
            saldoAtual = saldoAnterior.add(quantidade);
            movimentacao.setSetor(null); // Entrada vem de fornecedor, não vai para setor

        } else if (movimentacao.getTipo() == TipoMovimentacao.SAIDA) {
            if (movimentacao.getSetor() == null || movimentacao.getSetor().getId() == null) {
                throw new IllegalArgumentException("O setor de destino é obrigatório para movimentações de saída.");
            }

            Setor setor = setorRepository.findById(movimentacao.getSetor().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Setor de destino não encontrado."));

            if (Boolean.FALSE.equals(setor.getAtivo())) {
                throw new IllegalStateException("Não é possível destinar insumos para um setor inativo.");
            }

            if (saldoAnterior.compareTo(quantidade) < 0) {
                throw new IllegalStateException(
                        String.format("Estoque insuficiente! Saldo atual: %s, Quantidade solicitada: %s",
                                saldoAnterior, quantidade)
                );
            }

            saldoAtual = saldoAnterior.subtract(quantidade);
            movimentacao.setSetor(setor);

        } else {
            throw new IllegalArgumentException("Tipo de movimentação inválido. Utilize 'ENTRADA' ou 'SAIDA'.");
        }

        // 5. Atualização do saldo no Insumo
        insumo.setQuantidadeAtual(saldoAtual);
        insumoRepository.save(insumo);

        // 6. Preenchimento automático dos dados da Movimentação
        movimentacao.setId(null); // Garante criação de novo registro
        movimentacao.setInsumo(insumo);
        movimentacao.setUsuario(usuario);
        movimentacao.setSaldoAnterior(saldoAnterior);
        movimentacao.setSaldoAtual(saldoAtual);

        if (movimentacao.getDataMovimentacao() == null) {
            movimentacao.setDataMovimentacao(LocalDate.now());
        }

        movimentacao.setDataRegistro(OffsetDateTime.now());

        // 7. Persistência no banco
        return movimentacaoRepository.save(movimentacao);
    }

    public List<Movimentacao> listarTodas() {
        return movimentacaoRepository.findAll();
    }

    public List<Movimentacao> buscarPorInsumo(Integer insumoId) {
        return movimentacaoRepository.findByInsumoId(insumoId);
    }
}