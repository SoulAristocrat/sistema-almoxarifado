package com.industria.sistema_almoxarifado.service;
import com.industria.sistema_almoxarifado.model.Fornecedor;
import com.industria.sistema_almoxarifado.repository.FornecedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class FornecedorService {

    private final FornecedorRepository fornecedorRepository;

    public FornecedorService(FornecedorRepository fornecedorRepository) {
        this.fornecedorRepository = fornecedorRepository;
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

        // Remove pontos, barra, traço e espaços, deixando só os 14 números
        String cnpjLimpo = fornecedor.getCnpj().replaceAll("\\D", "");
        if (cnpjLimpo.length() != 14) {
            throw new IllegalArgumentException("O CNPJ deve conter exatamente 14 dígitos numéricos.");
        }
        fornecedor.setCnpj(cnpjLimpo);
        // --- FIM DO TRECHO ALTERADO ---

        if (fornecedor.getId() == null) {
            if (fornecedorRepository.existsByCnpj(fornecedor.getCnpj())) {
                throw new IllegalArgumentException("Já existe um fornecedor cadastrado com este CNPJ.");
            }
        }  else {
        Fornecedor fornecedorBanco = buscarPorId(fornecedor.getId());

        Optional<Fornecedor> fornecedorExistente = fornecedorRepository.findByCnpj(fornecedor.getCnpj());
        if (fornecedorExistente.isPresent() && !fornecedorExistente.get().getId().equals(fornecedor.getId())) {
            throw new IllegalArgumentException("Já existe outro fornecedor cadastrado com este CNPJ.");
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


    public List<Fornecedor> listarTodos() {
        return fornecedorRepository.findAll();
    }

    public List<Fornecedor> listarAtivos() {
        return fornecedorRepository.findByAtivoTrue();
    }

    public Fornecedor buscarPorId(Integer id) {
        return fornecedorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Fornecedor não encontrado para o ID: " + id));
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