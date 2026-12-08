package com.industria.sistema_almoxarifado.controller;

import com.industria.sistema_almoxarifado.dto.SetorCreateRequestDTO;
import com.industria.sistema_almoxarifado.dto.SetorResponseDTO;
import com.industria.sistema_almoxarifado.dto.SetorUpdateRequestDTO;
import com.industria.sistema_almoxarifado.model.Setor;
import com.industria.sistema_almoxarifado.service.SetorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/setores")
public class SetorController {

    private final SetorService setorService;

    public SetorController(SetorService setorService){
        this.setorService=setorService;
    }

    @PostMapping
    public ResponseEntity<SetorResponseDTO> salvar(@Valid @RequestBody SetorCreateRequestDTO dto){
        Setor setor = new Setor();
        setor.setNome(dto.nome());
        setor.setDescricao(dto.descricao());

        Setor novoSetor = setorService.salvar(setor);
        return ResponseEntity.status(201).body(SetorResponseDTO.fromEntity(novoSetor));
    }

    @GetMapping
    public ResponseEntity<List<SetorResponseDTO>> listarAtivos(@RequestParam(required = false) String ativo){
        List<SetorResponseDTO> setores = setorService.listar(ativo)
                .stream()
                .map(SetorResponseDTO::fromEntity)
                .toList();
        return ResponseEntity.ok(setores);
    }

    @GetMapping("/{id}")
    // esse @pathvariable guarda o ID que o ususario mandar la no http
    public ResponseEntity<SetorResponseDTO> buscarPorId(@PathVariable Integer id) {
        Setor setor = setorService.buscarPorId(id);
        return ResponseEntity.ok(SetorResponseDTO.fromEntity(setor));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SetorResponseDTO> atualizar(@PathVariable Integer id, @Valid @RequestBody SetorUpdateRequestDTO dto){
        Setor setor = new Setor();
        setor.setId(id);
        setor.setNome(dto.nome());
        setor.setDescricao(dto.descricao());
        setor.setAtivo(dto.ativo());

        Setor setorAtualizado = setorService.salvar(setor);
        return ResponseEntity.ok(SetorResponseDTO.fromEntity(setorAtualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        setorService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}