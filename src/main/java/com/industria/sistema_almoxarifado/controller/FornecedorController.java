package com.industria.sistema_almoxarifado.controller;

import com.industria.sistema_almoxarifado.dto.FornecedorCreateRequestDTO;
import com.industria.sistema_almoxarifado.dto.FornecedorResponseDTO;
import com.industria.sistema_almoxarifado.dto.FornecedorUpdateRequestDTO;
import com.industria.sistema_almoxarifado.model.Fornecedor;
import com.industria.sistema_almoxarifado.service.FornecedorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fornecedores")
public class FornecedorController {
    //conectando o controller ao service
    private final FornecedorService fornecedorService;

    public FornecedorController(FornecedorService fornecedorService) {
        this.fornecedorService = fornecedorService;
    }

    @PostMapping
    public ResponseEntity<FornecedorResponseDTO> salvar(@Valid @RequestBody FornecedorCreateRequestDTO dto) {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setNome(dto.nome());
        fornecedor.setCnpj(dto.cnpj());
        fornecedor.setTelefone(dto.telefone());

        Fornecedor novoFornecedor = fornecedorService.salvar(fornecedor);
        return ResponseEntity.status(201).body(FornecedorResponseDTO.fromEntity(novoFornecedor));
    }

    @GetMapping
    public ResponseEntity<List<FornecedorResponseDTO>> listarAtivos(@RequestParam(required = false) String ativo) {
        List<FornecedorResponseDTO> fornecedores = fornecedorService.listar(ativo)
                .stream()
                .map(FornecedorResponseDTO::fromEntity)
                .toList();
        return ResponseEntity.ok(fornecedores);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FornecedorResponseDTO> buscarPorId(@PathVariable Integer id) {
        Fornecedor fornecedor = fornecedorService.buscarPorId(id);
        return ResponseEntity.ok(FornecedorResponseDTO.fromEntity(fornecedor));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FornecedorResponseDTO> atualizar(@PathVariable Integer id,
                                                           @Valid @RequestBody FornecedorUpdateRequestDTO dto) {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setId(id);
        fornecedor.setNome(dto.nome());
        fornecedor.setCnpj(dto.cnpj());
        fornecedor.setTelefone(dto.telefone());
        fornecedor.setAtivo(dto.ativo());

        Fornecedor fornecedorAtualizado = fornecedorService.salvar(fornecedor);
        return ResponseEntity.ok(FornecedorResponseDTO.fromEntity(fornecedorAtualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        fornecedorService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}