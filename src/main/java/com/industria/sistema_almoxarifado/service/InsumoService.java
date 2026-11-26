package com.industria.sistema_almoxarifado.service;
import com.industria.sistema_almoxarifado.repository.MovimentacaoRepository;
import com.industria.sistema_almoxarifado.model.Fornecedor;
import com.industria.sistema_almoxarifado.model.Insumo;
import com.industria.sistema_almoxarifado.repository.FornecedorRepository;
import com.industria.sistema_almoxarifado.repository.InsumoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class InsumoService {

    private final InsumoRepository insumoRepository;
    private final FornecedorRepository fornecedorRepository;
    private final MovimentacaoRepository movimentacaoRepository;

   public InsumoService(
        InsumoRepository insumoRepository,
        FornecedorRepository fornecedorRepository,
        MovimentacaoRepository movimentacaoRepository) {

    this.insumoRepository = insumoRepository;
    this.fornecedorRepository = fornecedorRepository;
    this.movimentacaoRepository = movimentacaoRepository;
}

    @Transactional
    public Insumo salvar(Insumo insumo) {
        if (insumo.getNome() == null || insumo.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome do insumo é obrigatório.");
        }

        if (insumo.getUnidadeMedida() == null || insumo.getUnidadeMedida().isBlank()) {
            throw new IllegalArgumentException("A unidade de medida é obrigatória (ex: KG, L, UN).");
        }

        if (insumo.getFornecedor() == null || insumo.getFornecedor().getId() == null) {
            throw new IllegalArgumentException("O fornecedor do insumo deve ser informado.");
        }


        Fornecedor fornecedor = fornecedorRepository.findById(insumo.getFornecedor().getId())
                .orElseThrow(() -> new IllegalArgumentException("Fornecedor não encontrado."));

        if (Boolean.FALSE.equals(fornecedor.getAtivo())) {
            throw new IllegalStateException("Não é possível vincular um insumo a um fornecedor inativo.");
        }

        insumo.setNome(insumo.getNome().trim());
        insumo.setUnidadeMedida(insumo.getUnidadeMedida().trim().toUpperCase());
        insumo.setFornecedor(fornecedor);


        if (insumo.getEstoqueMinimo() == null) {
            insumo.setEstoqueMinimo(BigDecimal.ZERO);
        } else if (insumo.getEstoqueMinimo().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("O estoque mínimo não pode ser negativo.");
        }

        if (insumo.getId() == null) {
            if (insumoRepository.existsByNomeIgnoreCase(insumo.getNome())) {
                throw new IllegalArgumentException("Já existe um insumo cadastrado com este nome.");
            }

            insumo.setQuantidadeAtual(BigDecimal.ZERO);

            if (insumo.getAtivo() == null) {
                insumo.setAtivo(true);
            }
        }  else {
        Insumo insumoBanco = buscarPorId(insumo.getId());

        Optional<Insumo> insumoExistente = insumoRepository.findByNomeIgnoreCase(insumo.getNome());
        if (insumoExistente.isPresent() && !insumoExistente.get().getId().equals(insumo.getId())) {
            throw new IllegalArgumentException("Já existe outro insumo cadastrado com este nome.");
        }

        insumo.setQuantidadeAtual(insumoBanco.getQuantidadeAtual());

        if (insumo.getAtivo() == null) {
            insumo.setAtivo(insumoBanco.getAtivo());
        }
    }

        return insumoRepository.save(insumo);
    }

    public List<Insumo> listarTodos() {
        return insumoRepository.findAll();
    }

    public List<Insumo> listarAtivos() {
        return insumoRepository.findByAtivoTrue();
    }

    public List<Insumo> listarEstoqueBaixo() {
        return insumoRepository.buscarEstoqueAbaixoDoMinimo();
    }

    public Insumo buscarPorId(Integer id) {
        return insumoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Insumo não encontrado para o ID: " + id));
    }

    @Transactional
    public void inativar(Integer id) {
        Insumo insumo = buscarPorId(id);
        insumo.setAtivo(false);
        insumoRepository.save(insumo);
    }

    @Transactional
    public void reativar(Integer id) {
        Insumo insumo = buscarPorId(id);
        insumo.setAtivo(true);
        insumoRepository.save(insumo);
    }
    @Transactional
public void excluir(Integer id) {

    Insumo insumo = buscarPorId(id);

    boolean possuiMovimentacoes =
            movimentacaoRepository.existsByInsumo_Id(id);

    if (possuiMovimentacoes) {
        insumo.setAtivo(false);
        insumoRepository.save(insumo);
    } else {
        insumoRepository.delete(insumo);
    }
}
}
