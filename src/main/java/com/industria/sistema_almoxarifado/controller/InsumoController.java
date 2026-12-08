package com.industria.sistema_almoxarifado.controller;

import com.industria.sistema_almoxarifado.dto.InsumoCreateRequestDTO;
import com.industria.sistema_almoxarifado.dto.InsumoResponseDTO;
import com.industria.sistema_almoxarifado.dto.InsumoUpdateRequestDTO;
import com.industria.sistema_almoxarifado.model.Fornecedor;
import com.industria.sistema_almoxarifado.model.Insumo;
import com.industria.sistema_almoxarifado.service.InsumoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/insumos")
public class InsumoController {

    private final InsumoService insumoService;

    public InsumoController(InsumoService insumoService) {
        this.insumoService = insumoService;
    }

    @PostMapping
    public ResponseEntity<InsumoResponseDTO> salvar(@Valid @RequestBody InsumoCreateRequestDTO dto) {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setId(dto.fornecedorId());

        Insumo insumo = new Insumo();
        insumo.setNome(dto.nome());
        insumo.setUnidadeMedida(dto.unidadeMedida());
        insumo.setEstoqueMinimo(dto.estoqueMinimo());
        insumo.setFornecedor(fornecedor);

        Insumo novoInsumo = insumoService.salvar(insumo);
        return ResponseEntity.status(201).body(InsumoResponseDTO.fromEntity(novoInsumo));
    }

    @GetMapping
    public ResponseEntity<List<InsumoResponseDTO>> listarTodos(
            @RequestParam(required = false) String ativo,
            @RequestParam(required = false) String nome) {
        List<InsumoResponseDTO> insumos = insumoService.listar(ativo, nome)
                .stream()
                .map(InsumoResponseDTO::fromEntity)
                .toList();
        return ResponseEntity.ok(insumos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<InsumoResponseDTO> buscarPorId(@PathVariable Integer id) {
        Insumo insumo = insumoService.buscarPorId(id);
        return ResponseEntity.ok(InsumoResponseDTO.fromEntity(insumo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InsumoResponseDTO> atualizar(@PathVariable Integer id,
                                                       @Valid @RequestBody InsumoUpdateRequestDTO dto) {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setId(dto.fornecedorId());

        Insumo insumo = new Insumo();
        insumo.setId(id);
        insumo.setNome(dto.nome());
        insumo.setUnidadeMedida(dto.unidadeMedida());
        insumo.setEstoqueMinimo(dto.estoqueMinimo());
        insumo.setFornecedor(fornecedor);
        insumo.setAtivo(dto.ativo());

        Insumo insumoAtualizado = insumoService.salvar(insumo);
        return ResponseEntity.ok(InsumoResponseDTO.fromEntity(insumoAtualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        insumoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}