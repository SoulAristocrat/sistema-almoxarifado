package com.industria.sistema_almoxarifado.service;

import com.industria.sistema_almoxarifado.exception.RecursoNaoEncontradoException;
import com.industria.sistema_almoxarifado.model.Setor;
import com.industria.sistema_almoxarifado.repository.MovimentacaoRepository;
import com.industria.sistema_almoxarifado.repository.SetorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SetorService {

    private final SetorRepository setorRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public SetorService(SetorRepository setorRepository, MovimentacaoRepository movimentacaoRepository) {
        this.setorRepository = setorRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @Transactional
    public Setor salvar(Setor setor) {
        if (setor.getNome() == null || setor.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome do setor é obrigatório.");
        }

        if (setor.getDescricao() == null || setor.getDescricao().isBlank()) {
            throw new IllegalArgumentException("A descrição do setor é obrigatória.");
        }

        setor.setNome(setor.getNome().trim());
        setor.setDescricao(setor.getDescricao().trim());

        if (setor.getId() == null) {
            if (setorRepository.existsByNomeIgnoreCaseAndAtivoTrue(setor.getNome())) {
                throw new IllegalStateException("Já existe um setor ativo cadastrado com o nome '" + setor.getNome() + "'.");
            }
            if (setor.getAtivo() == null) {
                setor.setAtivo(true);
            }
        } else {
            Setor setorBanco = buscarPorId(setor.getId());

            boolean vaiFicarAtivo = setor.getAtivo() != null
                    ? setor.getAtivo()
                    : Boolean.TRUE.equals(setorBanco.getAtivo());

            if (vaiFicarAtivo) {
                Optional<Setor> setorExistente = setorRepository.findByNomeIgnoreCaseAndAtivoTrue(setor.getNome());
                if (setorExistente.isPresent() && !setorExistente.get().getId().equals(setor.getId())) {
                    throw new IllegalStateException("Já existe outro setor ativo cadastrado com o nome '" + setor.getNome() + "'.");
                }
            }

            setor.setAtivo(vaiFicarAtivo);
        }

        return setorRepository.save(setor);
    }

    public List<Setor> listar(String ativo) {
        if (ativo == null || ativo.equalsIgnoreCase("true")) {
            return setorRepository.findByAtivoTrueOrderByIdAsc();
        }
        if (ativo.equalsIgnoreCase("false")) {
            return setorRepository.findByAtivoFalseOrderByIdAsc();
        }
        if (ativo.equalsIgnoreCase("todos")) {
            return setorRepository.findAllByOrderByIdAsc();
        }
        throw new IllegalArgumentException("Parâmetro 'ativo' inválido. Utilize true, false ou todos.");
    }

    public List<Setor> listarTodos() {
        return setorRepository.findAll();
    }

    public List<Setor> listarAtivos() {
        return setorRepository.findByAtivoTrue();
    }

    public Setor buscarPorId(Integer id) {
        return setorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Setor não encontrado para o ID: " + id));
    }

    @Transactional
    public void inativar(Integer id) {
        Setor setor = buscarPorId(id);
        setor.setAtivo(false);
        setorRepository.save(setor);
    }

    @Transactional
    public void reativar(Integer id) {
        Setor setor = buscarPorId(id);
        if (setorRepository.existsByNomeIgnoreCaseAndAtivoTrue(setor.getNome())) {
            throw new IllegalStateException("Já existe um setor ativo cadastrado com o nome '" + setor.getNome() + "'.");
        }
        setor.setAtivo(true);
        setorRepository.save(setor);
    }

    @Transactional
    public void excluir(Integer id) {
        Setor setor = buscarPorId(id);
        if (movimentacaoRepository.existsBySetor_Id(id)) {
            setor.setAtivo(false);
            setorRepository.save(setor);
        } else {
            setorRepository.delete(setor);
        }
    }
}