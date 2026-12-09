package com.industria.sistema_almoxarifado.controller;

import com.industria.sistema_almoxarifado.dto.UsuarioCreateRequestDTO;
import com.industria.sistema_almoxarifado.dto.UsuarioResponseDTO;
import com.industria.sistema_almoxarifado.dto.UsuarioUpdateRequestDTO;
import com.industria.sistema_almoxarifado.model.Usuario;
import com.industria.sistema_almoxarifado.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> salvar(@Valid @RequestBody UsuarioCreateRequestDTO dto) {
        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome());
        usuario.setLogin(dto.login());
        usuario.setSenha(dto.senha());

        Usuario novoUsuario = usuarioService.salvar(usuario);
        return ResponseEntity.status(201).body(UsuarioResponseDTO.fromEntity(novoUsuario));
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> buscarUsuarioLogado(Authentication authentication) {
        Usuario usuarioLogado = (Usuario) authentication.getPrincipal();
        return ResponseEntity.ok(UsuarioResponseDTO.fromEntity(usuarioLogado));
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarAtivos(@RequestParam(required = false) String ativo) {
        List<UsuarioResponseDTO> usuarios = usuarioService.listar(ativo)
                .stream()
                .map(UsuarioResponseDTO::fromEntity)
                .toList();
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> buscarPorId(@PathVariable Integer id) {
        Usuario usuario = usuarioService.buscarPorId(id);
        return ResponseEntity.ok(UsuarioResponseDTO.fromEntity(usuario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> atualizar(@PathVariable Integer id,
                                                        @Valid @RequestBody UsuarioUpdateRequestDTO dto) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNome(dto.nome());
        usuario.setLogin(dto.login());
        usuario.setAtivo(dto.ativo());

        Usuario usuarioAtualizado = usuarioService.salvar(usuario);
        return ResponseEntity.ok(UsuarioResponseDTO.fromEntity(usuarioAtualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> inativar(@PathVariable Integer id) {
        usuarioService.inativar(id);
        return ResponseEntity.noContent().build();
    }
}