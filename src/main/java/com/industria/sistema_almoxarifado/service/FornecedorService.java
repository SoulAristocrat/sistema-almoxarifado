package com.industria.sistema_almoxarifado.service;

import com.industria.sistema_almoxarifado.exception.RecursoNaoEncontradoException;
import com.industria.sistema_almoxarifado.model.Fornecedor;
import com.industria.sistema_almoxarifado.repository.FornecedorRepository;
import com.industria.sistema_almoxarifado.repository.InsumoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class FornecedorService {

    private final FornecedorRepository fornecedorRepository;
    private final InsumoRepository insumoRepository;

    public FornecedorService(FornecedorRepository fornecedorRepository, InsumoRepository insumoRepository) {
        this.fornecedorRepository = fornecedorRepository;
        this.insumoRepository = insumoRepository;
    }

    @Transactional
    public Fornecedor salvar(Fornecedor fornecedor) {
        if (fornecedor.getNome() == null || fornecedor.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome do fornecedor é obrigatório.");
        }
        fornecedor.setNome(fornecedor.getNome().trim());

        if (fornecedor.getCnpj() == null || fornecedor.getCnpj().isBlank()) {
            throw new IllegalArgumentException("O CNPJ do fornecedor é obrigatório.");
        }

        // tira ponto barra traço e espaços, ai deixa só os 14 numeros do CNPJ
        String cnpjLimpo = fornecedor.getCnpj().replaceAll("\\D", "");
        if (cnpjLimpo.length() != 14) {
            throw new IllegalArgumentException("O CNPJ deve conter exatamente 14 dígitos numéricos.");
        }
        fornecedor.setCnpj(cnpjLimpo);

        if (fornecedor.getId() == null) {
            if (fornecedorRepository.existsByCnpj(fornecedor.getCnpj())) {
                throw new IllegalStateException("Já existe um fornecedor cadastrado com este CNPJ.");
            }
        } else {
            Fornecedor fornecedorBanco = buscarPorId(fornecedor.getId());

            Optional<Fornecedor> fornecedorExistente = fornecedorRepository.findByCnpj(fornecedor.getCnpj());
            if (fornecedorExistente.isPresent() && !fornecedorExistente.get().getId().equals(fornecedor.getId())) {
                throw new IllegalStateException("Já existe outro fornecedor cadastrado com este CNPJ.");
            }

            if (fornecedor.getAtivo() == null) {
                fornecedor.setAtivo(fornecedorBanco.getAtivo());
            }
        }

        if (fornecedor.getAtivo() == null) {
            fornecedor.setAtivo(true);
        }

        return fornecedorRepository.save(fornecedor);
    }

    public List<Fornecedor> listar(String ativo) {
        if (ativo == null || ativo.equalsIgnoreCase("true")) {
            return fornecedorRepository.findByAtivoTrueOrderByIdAsc();
        }
        if (ativo.equalsIgnoreCase("false")) {
            return fornecedorRepository.findByAtivoFalseOrderByIdAsc();
        }
        if (ativo.equalsIgnoreCase("todos")) {
            return fornecedorRepository.findAllByOrderByIdAsc();
        }
        throw new IllegalArgumentException("Parâmetro 'ativo' inválido. Utilize true, false ou todos.");
    }

    public List<Fornecedor> listarTodos() {
        return fornecedorRepository.findAll();
    }

    public List<Fornecedor> listarAtivos() {
        return fornecedorRepository.findByAtivoTrue();
    }

    public Fornecedor buscarPorId(Integer id) {
        return fornecedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor não encontrado para o ID: " + id));
    }

    @Transactional
    public void excluir(Integer id) {
        Fornecedor fornecedor = buscarPorId(id);
        if (insumoRepository.existsByFornecedor_Id(id)) {
            fornecedor.setAtivo(false);
            fornecedorRepository.save(fornecedor);
        } else {
            fornecedorRepository.delete(fornecedor);
        }
    }

    @Transactional
    public void inativar(Integer id) {
        Fornecedor fornecedor = buscarPorId(id);
        fornecedor.setAtivo(false);
        fornecedorRepository.save(fornecedor);
    }

    @Transactional
    public void reativar(Integer id) {
        Fornecedor fornecedor = buscarPorId(id);
        fornecedor.setAtivo(true);
        fornecedorRepository.save(fornecedor);
    }
}
