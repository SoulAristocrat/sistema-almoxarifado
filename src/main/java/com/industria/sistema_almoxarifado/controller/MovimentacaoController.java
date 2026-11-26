package com.industria.sistema_almoxarifado.controller;

import com.industria.sistema_almoxarifado.model.Movimentacao;
import com.industria.sistema_almoxarifado.service.MovimentacaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movimentacoes")
public class MovimentacaoController {

    private final MovimentacaoService movimentacaoService;

    public MovimentacaoController(MovimentacaoService movimentacaoService) {
        this.movimentacaoService = movimentacaoService;
    }

    // Registra uma ENTRADA ou SAIDA e atualiza o estoque do insumo (Retorna 201 Created)
    @PostMapping
    public ResponseEntity<Movimentacao> registrar(@RequestBody Movimentacao movimentacao) {
        Movimentacao novaMovimentacao = movimentacaoService.registrarMovimentacao(movimentacao);
        return ResponseEntity.status(HttpStatus.CREATED).body(novaMovimentacao);
    }

    // Lista todo o histórico de movimentações do almoxarifado
    @GetMapping
    public ResponseEntity<List<Movimentacao>> listarTodas() {
        return ResponseEntity.ok(movimentacaoService.listarTodas());
    }

    // Filtra o histórico de entradas e saídas de um único insumo
    @GetMapping("/insumo/{insumoId}")
    public ResponseEntity<List<Movimentacao>> buscarPorInsumo(@PathVariable Integer insumoId) {
        return ResponseEntity.ok(movimentacaoService.buscarPorInsumo(insumoId));
    }
}