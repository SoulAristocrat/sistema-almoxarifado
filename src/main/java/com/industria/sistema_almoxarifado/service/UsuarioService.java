package com.industria.sistema_almoxarifado.service;

import com.industria.sistema_almoxarifado.exception.RecursoNaoEncontradoException;
import com.industria.sistema_almoxarifado.model.Usuario;
import com.industria.sistema_almoxarifado.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario salvar(Usuario usuario) {
        if (usuario.getNome() == null || usuario.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome do usuário é obrigatório.");
        }

        if (usuario.getLogin() == null || usuario.getLogin().isBlank()) {
            throw new IllegalArgumentException("O login é obrigatório.");
        }

        usuario.setNome(usuario.getNome().trim());
        usuario.setLogin(usuario.getLogin().trim().toLowerCase());

        if (usuario.getId() == null) {
            if (usuarioRepository.existsByLogin(usuario.getLogin())) {
                throw new IllegalStateException("Login já cadastrado.");
            }
            if (usuario.getSenha() == null || usuario.getSenha().isBlank() || usuario.getSenha().length() < 8) {
                throw new IllegalArgumentException("A senha é obrigatória e deve ter no mínimo 8 caracteres.");
            }
            if (usuario.getAtivo() == null) {
                usuario.setAtivo(true);
            }
        } else {
            Usuario usuarioBanco = buscarPorId(usuario.getId());

            Optional<Usuario> usuarioExistente = usuarioRepository.findByLogin(usuario.getLogin());
            if (usuarioExistente.isPresent() && !usuarioExistente.get().getId().equals(usuario.getId())) {
                throw new IllegalStateException("Login já cadastrado.");
            }

            // Contrato: PUT /api/usuarios/{id} não permite alterar senha
            usuario.setSenha(usuarioBanco.getSenha());

            if (usuario.getAtivo() == null) {
                usuario.setAtivo(usuarioBanco.getAtivo());
            }
        }

        return usuarioRepository.save(usuario);
    }

    public List<Usuario> listar(String ativo) {
        if (ativo == null || ativo.equalsIgnoreCase("true")) {
            return usuarioRepository.findByAtivoTrueOrderByIdAsc();
        }
        if (ativo.equalsIgnoreCase("false")) {
            return usuarioRepository.findByAtivoFalseOrderByIdAsc();
        }
        if (ativo.equalsIgnoreCase("todos")) {
            return usuarioRepository.findAllByOrderByIdAsc();
        }
        throw new IllegalArgumentException("Parâmetro 'ativo' inválido. Utilize true, false ou todos.");
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public List<Usuario> listarAtivos() {
        return usuarioRepository.findByAtivoTrue();
    }

    public Usuario buscarPorId(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado para o ID: " + id));
    }

    @Transactional
    public void inativar(Integer id) {
        Usuario usuario = buscarPorId(id);
        usuario.setAtivo(false);
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void reativar(Integer id) {
        Usuario usuario = buscarPorId(id);
        usuario.setAtivo(true);
        usuarioRepository.save(usuario);
    }

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }
}