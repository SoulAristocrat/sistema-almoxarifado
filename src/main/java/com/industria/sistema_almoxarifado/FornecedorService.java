package com.industria.sistema_almoxarifado.service;

import com.industria.sistema_almoxarifado.model.Fornecedor;
import com.industria.sistema_almoxarifado.repository.FornecedorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class FornecedorService {

    @Autowired
    private FornecedorRepository fornecedorRepository;

    @Transactional
    public Fornecedor salvar(Fornecedor fornecedor) {
        if (fornecedor.getId() == null && fornecedorRepository.existsByCnpj(fornecedor.getCnpj())) {
            throw new IllegalArgumentException("Já existe um fornecedor cadastrado com este CPNJ.");
        }
        return fornecedorRepository.save(fornecedor);
    }
    public List<Fornecedor> listarTodos() {
        return fornecedorRepository.findAll();
    }

    public Optional<Fornecedor> buscarPorId(Integer id) {
        return fornecedorRepository.findById(id);
    }

    @Transactional
    public void inativar(Integer id) {
        Fornecedor fornecedor = fornecedorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Fornecedor não encontrado."));

        fornecedor.setAtivo(false);
        fornecedorRepository.save(fornecedor);
    }
}