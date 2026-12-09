package com.industria.sistema_almoxarifado.controller;

import com.industria.sistema_almoxarifado.dto.AlertaEstoqueResponseDTO;
import com.industria.sistema_almoxarifado.service.InsumoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alertas")
public class AlertaController {
    private final InsumoService insumoService;

    public AlertaController(InsumoService insumoService) {
        this.insumoService = insumoService;
    }

    @GetMapping("/api/estoque")
    public ResponseEntity<List<AlertaEstoqueResponseDTO>> listarAlertasEstoque() {
        List<AlertaEstoqueResponseDTO> alertas = insumoService.listarEstoqueBaixo()
                .stream()
                .map(AlertaEstoqueResponseDTO::fromEntity)
                .toList();
        return ResponseEntity.ok(alertas);
    }
}