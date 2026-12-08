package com.industria.sistema_almoxarifado.service;

import com.industria.sistema_almoxarifado.exception.RecursoNaoEncontradoException;
import com.industria.sistema_almoxarifado.model.Fornecedor;
import com.industria.sistema_almoxarifado.model.Insumo;
import com.industria.sistema_almoxarifado.repository.FornecedorRepository;
import com.industria.sistema_almoxarifado.repository.InsumoRepository;
import com.industria.sistema_almoxarifado.repository.MovimentacaoRepository;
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
            throw new IllegalArgumentException("A unidade de medida é obrigatória (UN, KG ou L).");
        }

        if (insumo.getFornecedor() == null || insumo.getFornecedor().getId() == null) {
            throw new IllegalArgumentException("O fornecedor do insumo deve ser informado.");
        }

        String unidade = insumo.getUnidadeMedida().trim().toUpperCase();
        if (!unidade.equals("UN") && !unidade.equals("KG") && !unidade.equals("L")) {
            throw new IllegalArgumentException("Unidade de medida inválida. Utilize UN, KG ou L.");
        }

        if (insumo.getEstoqueMinimo() == null) {
            insumo.setEstoqueMinimo(BigDecimal.ZERO);
        } else if (insumo.getEstoqueMinimo().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("O estoque mínimo não pode ser negativo.");
        }

        int casasEstoqueMinimo = insumo.getEstoqueMinimo().stripTrailingZeros().scale();
        if (unidade.equals("UN") && casasEstoqueMinimo > 0) {
            throw new IllegalArgumentException("Para insumos em UN, o estoque mínimo deve ser um número inteiro.");
        }
        if ((unidade.equals("KG") || unidade.equals("L")) && casasEstoqueMinimo > 3) {
            throw new IllegalArgumentException("Para insumos em KG ou L, o estoque mínimo permite no máximo 3 casas decimais.");
        }

        Fornecedor fornecedor = fornecedorRepository.findById(insumo.getFornecedor().getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor não encontrado."));

        insumo.setNome(insumo.getNome().trim());
        insumo.setUnidadeMedida(unidade);
        insumo.setFornecedor(fornecedor);

        if (insumo.getId() == null) {
            if (Boolean.FALSE.equals(fornecedor.getAtivo())) {
                throw new IllegalStateException("Não é possível vincular um insumo a um fornecedor inativo.");
            }

            if (insumoRepository.existsByNomeIgnoreCase(insumo.getNome())) {
                throw new IllegalStateException("Já existe um insumo cadastrado com este nome.");
            }

            insumo.setQuantidadeAtual(BigDecimal.ZERO);

            if (insumo.getAtivo() == null) {
                insumo.setAtivo(true);
            }
        } else {
            Insumo insumoBanco = buscarPorId(insumo.getId());

            boolean fornecedorAlterado = !insumoBanco.getFornecedor().getId().equals(fornecedor.getId());
            if (fornecedorAlterado && Boolean.FALSE.equals(fornecedor.getAtivo())) {
                throw new IllegalStateException("Não é possível vincular um insumo a um fornecedor inativo.");
            }

            if (!insumoBanco.getUnidadeMedida().equalsIgnoreCase(unidade)
                    && movimentacaoRepository.existsByInsumo_Id(insumo.getId())) {
                throw new IllegalStateException("Não é possível alterar a unidade de medida de um insumo que já possui movimentações.");
            }
            Optional<Insumo> insumoExistente = insumoRepository.findByNomeIgnoreCase(insumo.getNome());
            if (insumoExistente.isPresent() && !insumoExistente.get().getId().equals(insumo.getId())) {
                throw new IllegalStateException("Já existe outro insumo cadastrado com este nome.");
            }

            insumo.setQuantidadeAtual(insumoBanco.getQuantidadeAtual());

            if (insumo.getAtivo() == null) {
                insumo.setAtivo(insumoBanco.getAtivo());
            }
        }
        return insumoRepository.save(insumo);
    }
    public List<Insumo> listar(String ativo, String nome) {
        Boolean filtroAtivo;
        if (ativo == null || ativo.equalsIgnoreCase("true")) {
            filtroAtivo = Boolean.TRUE;
        } else if (ativo.equalsIgnoreCase("false")) {
            filtroAtivo = Boolean.FALSE;
        } else if (ativo.equalsIgnoreCase("todos")) {
            filtroAtivo = null;
        } else {
            throw new IllegalArgumentException("Parâmetro 'ativo' inválido. Utilize true, false ou todos.");
        }

        String filtroNome = (nome != null && !nome.isBlank()) ? nome.trim() : null;
        return insumoRepository.buscarComFiltros(filtroAtivo, filtroNome);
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
                .orElseThrow(() -> new RecursoNaoEncontradoException("Insumo não encontrado para o ID: " + id));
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