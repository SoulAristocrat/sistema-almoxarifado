package com.industria.sistema_almoxarifado.service;

import com.industria.sistema_almoxarifado.model.Setor;
import com.industria.sistema_almoxarifado.repository.SetorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SetorService {

    @Autowired
    private SetorRepository setorRepository;

    /**
     * Salva ou atualiza um setor aplicando as validações de nome único.
     */
    @Transactional
    public Setor salvar(Setor setor) {

        // 1. Validação de preenchimento dos campos obrigatórios
        if (setor.getNome() == null || setor.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do setor é obrigatório.");
        }

        if (setor.getDescricao() == null || setor.getDescricao().trim().isEmpty()) {
            throw new IllegalArgumentException("A descrição do setor é obrigatória.");
        }

        // Normaliza o nome removendo espaços extras nas pontas
        setor.setNome(setor.getNome().trim());

        // 2. Validação de Nome Único
        // Caso seja um novo cadastro (id == null)
        if (setor.getId() == null) {
            if (setorRepository.existsByNome(setor.getNome())) {
                throw new IllegalArgumentException("Já existe um setor cadastrado com o nome '" + setor.getNome() + "'.");
            }
        } else {
            // Caso seja uma edição (id != null), garante que não conflite com outro setor existente
            Optional<Setor> setorExistente = setorRepository.findByNome(setor.getNome());
            if (setorExistente.isPresent() && !setorExistente.get().getId().equals(setor.getId())) {
                throw new IllegalArgumentException("Já existe outro setor cadastrado com o nome '" + setor.getNome() + "'.");
            }
        }

        // Garantia de status padrão ao criar
        if (setor.getAtivo() == null) {
            setor.setAtivo(true);
        }

        // 3. Persistência no banco
        return setorRepository.save(setor);
    }

    /**
     * Retorna a lista de todos os setores (ativos e inativos).
     */
    public List<Setor> listarTodos() {
        return setorRepository.findAll();
    }

    /**
     * Retorna apenas os setores ativos para exibição em seleções do sistema.
     */
    public List<Setor> listarAtivos() {
        return setorRepository.findByAtivoTrue();
    }

    /**
     * Busca um setor pelo seu ID.
     */
    public Setor buscarPorId(Integer id) {
        return setorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Setor não encontrado para o ID: " + id));
    }

    /**
     * Inativa um setor de forma lógica (Soft Delete).
     */
    @Transactional
    public void inativar(Integer id) {
        Setor setor = buscarPorId(id);
        setor.setAtivo(false);
        setorRepository.save(setor);
    }

    /**
     * Reativa um setor previamente inativado.
     */
    @Transactional
    public void reativar(Integer id) {
        Setor setor = buscarPorId(id);
        setor.setAtivo(true);
        setorRepository.save(setor);
    }
}