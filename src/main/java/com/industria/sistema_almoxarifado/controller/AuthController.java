package com.industria.sistema_almoxarifado.controller;

import com.industria.sistema_almoxarifado.dto.LoginRequestDTO;
import com.industria.sistema_almoxarifado.dto.LoginResponseDTO;
import com.industria.sistema_almoxarifado.dto.UsuarioResponseDTO;
import com.industria.sistema_almoxarifado.model.Usuario;
import com.industria.sistema_almoxarifado.repository.UsuarioRepository;
import com.industria.sistema_almoxarifado.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO dto) {
        String loginNormalizado = dto.login().trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByLogin(loginNormalizado).orElse(null);

        if (usuario == null
                || Boolean.FALSE.equals(usuario.getAtivo())
                || !passwordEncoder.matches(dto.senha(), usuario.getSenha())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "status", 401,
                    "mensagem", "Login ou senha inválidos.",
                    "timestamp", OffsetDateTime.now()
            ));
        }

        String token = jwtService.gerarToken(usuario.getLogin());

        LoginResponseDTO resposta = new LoginResponseDTO(
                token,
                "Bearer",
                jwtService.getExpirationSeconds(),
                UsuarioResponseDTO.fromEntity(usuario)
        );

        return ResponseEntity.ok(resposta);
    }
}