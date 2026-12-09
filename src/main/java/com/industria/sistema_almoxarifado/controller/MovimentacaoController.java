package com.industria.sistema_almoxarifado.controller;

import com.industria.sistema_almoxarifado.dto.MovimentacaoRequestDTO;
import com.industria.sistema_almoxarifado.dto.MovimentacaoResponseDTO;
import com.industria.sistema_almoxarifado.enums.TipoMovimentacao;
import com.industria.sistema_almoxarifado.model.Insumo;
import com.industria.sistema_almoxarifado.model.Movimentacao;
import com.industria.sistema_almoxarifado.model.Setor;
import com.industria.sistema_almoxarifado.model.Usuario;
import com.industria.sistema_almoxarifado.service.MovimentacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/movimentacoes")
public class MovimentacaoController {

    private final MovimentacaoService movimentacaoService;

    public MovimentacaoController(MovimentacaoService movimentacaoService) {
        this.movimentacaoService = movimentacaoService;
    }

    @PostMapping
    public ResponseEntity<MovimentacaoResponseDTO> registrar(@Valid @RequestBody MovimentacaoRequestDTO dto,
                                                             Authentication authentication) {
        Usuario usuarioLogado = (Usuario) authentication.getPrincipal();

        Insumo insumo = new Insumo();
        insumo.setId(dto.insumoId());

        Movimentacao movimentacao = new Movimentacao();
        movimentacao.setInsumo(insumo);
        movimentacao.setUsuario(usuarioLogado);
        movimentacao.setTipo(dto.tipo());
        movimentacao.setQuantidade(dto.quantidade());
        movimentacao.setDataMovimentacao(dto.dataMovimentacao());
        movimentacao.setLote(dto.lote());
        movimentacao.setValidade(dto.validade());

        if (dto.setorId() != null) {
            Setor setor = new Setor();
            setor.setId(dto.setorId());
            movimentacao.setSetor(setor);
        }

        Movimentacao novaMovimentacao = movimentacaoService.registrarMovimentacao(movimentacao);
        return ResponseEntity.status(HttpStatus.CREATED).body(MovimentacaoResponseDTO.fromEntity(novaMovimentacao));
    }

    @GetMapping
    public ResponseEntity<List<MovimentacaoResponseDTO>> listarTodas(
            @RequestParam(required = false) Integer insumoId,
            @RequestParam(required = false) Integer setorId,
            @RequestParam(required = false) Integer usuarioId,
            @RequestParam(required = false) TipoMovimentacao tipo,
            @RequestParam(required = false) LocalDate dataInicio,
            @RequestParam(required = false) LocalDate dataFim) {
        List<MovimentacaoResponseDTO> lista = movimentacaoService
                .listar(insumoId, setorId, usuarioId, tipo, dataInicio, dataFim)
                .stream()
                .map(MovimentacaoResponseDTO::fromEntity)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimentacaoResponseDTO> buscarPorId(@PathVariable Integer id) {
        Movimentacao mov = movimentacaoService.buscarPorId(id);
        return ResponseEntity.ok(MovimentacaoResponseDTO.fromEntity(mov));
    }
}