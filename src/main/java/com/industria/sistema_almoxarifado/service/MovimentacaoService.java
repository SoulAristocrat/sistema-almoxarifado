package com.industria.sistema_almoxarifado.service;

import com.industria.sistema_almoxarifado.enums.TipoMovimentacao;
import com.industria.sistema_almoxarifado.exception.RecursoNaoEncontradoException;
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

// camada principal de regras de negocio do estoque
// toda entrada e saida passa por aqui antes de tocar no banco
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

    // o transactional atualiza o saldo do insumo e grava no insumo
    // so que se qualquer validação der errado o spring da um rollback e desfaz tudo antes de tocar no banco
    @Transactional
    public Movimentacao registrarMovimentacao(Movimentacao movimentacao) {

        // validação de quantidade e tipo pra entrada e saida
        if (movimentacao.getQuantidade() == null || movimentacao.getQuantidade().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }

        if (movimentacao.getTipo() == null) {
            throw new IllegalArgumentException("O tipo de movimentação é obrigatório ('ENTRADA' ou 'SAIDA').");
        }

        // se o front n manda a data ai usa a do dia de hoooooje
        LocalDate dataMov = movimentacao.getDataMovimentacao() != null
                ? movimentacao.getDataMovimentacao()
                : LocalDate.now();

        if (dataMov.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data da movimentação não pode ser futura.");
        }

        // valida a presença de insumo e usuario
        if (movimentacao.getInsumo() == null || movimentacao.getInsumo().getId() == null) {
            throw new IllegalArgumentException("O insumo deve ser informado corretamente.");
        }

        if (movimentacao.getUsuario() == null || movimentacao.getUsuario().getId() == null) {
            throw new IllegalArgumentException("O usuário responsável deve ser informado.");
        }

        // busca a validação de status do insumo e usuario
        // alem de buscar com lock pessimista e impedir o " race condition "
        Insumo insumo = insumoRepository.buscarPorIdComLock(movimentacao.getInsumo().getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Insumo não encontrado."));

        if (Boolean.FALSE.equals(insumo.getAtivo())) {
            throw new IllegalStateException("Insumo inativo.");
        }

        int casasDecimais = movimentacao.getQuantidade().stripTrailingZeros().scale();
        if ("UN".equalsIgnoreCase(insumo.getUnidadeMedida()) && casasDecimais > 0) {
            throw new IllegalArgumentException("Para insumos em UN, a quantidade movimentada deve ser um número inteiro.");
        }
        if (("KG".equalsIgnoreCase(insumo.getUnidadeMedida()) || "L".equalsIgnoreCase(insumo.getUnidadeMedida())) && casasDecimais > 3) {
            throw new IllegalArgumentException("Para insumos em KG ou L, a quantidade permite no máximo 3 casas decimais.");
        }

        Usuario usuario = usuarioRepository.findById(movimentacao.getUsuario().getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

        if (Boolean.FALSE.equals(usuario.getAtivo())) {
            throw new IllegalStateException("Usuário inativo não pode registrar movimentações.");
        }

        // calculo de saldo dependendo do tipo de movimentação ( entrada ou saida )
        BigDecimal saldoAnterior = insumo.getQuantidadeAtual() != null
                ? insumo.getQuantidadeAtual()
                : BigDecimal.ZERO;

        BigDecimal quantidade = movimentacao.getQuantidade();
        BigDecimal saldoAtual;

        if (movimentacao.getTipo() == TipoMovimentacao.ENTRADA) {
            if (movimentacao.getValidade() != null && movimentacao.getValidade().isBefore(dataMov)) {
                throw new IllegalArgumentException("A data de validade não pode ser anterior à data da movimentação.");
            }
            if (movimentacao.getLote() != null && movimentacao.getLote().isBlank()) {
                movimentacao.setLote(null);
            }
            saldoAtual = saldoAnterior.add(quantidade);
            movimentacao.setSetor(null);

        } else if (movimentacao.getTipo() == TipoMovimentacao.SAIDA) {
            if ((movimentacao.getLote() != null && !movimentacao.getLote().isBlank()) || movimentacao.getValidade() != null) {
                throw new IllegalArgumentException("Movimentações de saída não devem informar lote ou validade.");
            }

            if (movimentacao.getSetor() == null || movimentacao.getSetor().getId() == null) {
                throw new IllegalArgumentException("O setor de destino é obrigatório para movimentações de saída.");
            }

            Setor setor = setorRepository.findById(movimentacao.getSetor().getId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Setor de destino não encontrado."));

            if (Boolean.FALSE.equals(setor.getAtivo())) {
                throw new IllegalStateException("Não é possível destinar insumos para um setor inativo.");
            }

            if (saldoAnterior.compareTo(quantidade) < 0) {
                throw new IllegalStateException("Quantidade solicitada superior ao estoque disponível");
            }

            saldoAtual = saldoAnterior.subtract(quantidade);
            movimentacao.setSetor(setor);
            movimentacao.setLote(null);
            movimentacao.setValidade(null);

        } else {
            throw new IllegalArgumentException("Tipo de movimentação inválido. Utilize 'ENTRADA' ou 'SAIDA'.");
        }

        // atualiza o saldo no insumo
        insumo.setQuantidadeAtual(saldoAtual);
        insumoRepository.save(insumo);

        // preenchimento automatico dos dados de movimentação
        movimentacao.setId(null);
        movimentacao.setInsumo(insumo);
        movimentacao.setUsuario(usuario);
        movimentacao.setSaldoAnterior(saldoAnterior);
        movimentacao.setSaldoAtual(saldoAtual);
        movimentacao.setDataMovimentacao(dataMov);
        movimentacao.setDataRegistro(OffsetDateTime.now());

        // salva no banco
        return movimentacaoRepository.save(movimentacao);
    }

    public List<Movimentacao> listar(Integer insumoId,
                                     Integer setorId,
                                     Integer usuarioId,
                                     TipoMovimentacao tipo,
                                     LocalDate dataInicio,
                                     LocalDate dataFim) {
        if (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim)) {
            throw new IllegalArgumentException("A dataInicio não pode ser posterior à dataFim.");
        }
        return movimentacaoRepository.buscarComFiltros(insumoId, setorId, usuarioId, tipo, dataInicio, dataFim);
    }

    public Movimentacao buscarPorId(Integer id) {
        return movimentacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Movimentação não encontrada para o ID: " + id));
    }

    public List<Movimentacao> listarTodas() {
        return movimentacaoRepository.findAll();
    }

    public List<Movimentacao> buscarPorInsumo(Integer insumoId) {
        return movimentacaoRepository.findByInsumoId(insumoId);
    }
}