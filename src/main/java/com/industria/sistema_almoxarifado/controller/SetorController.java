package com.industria.sistema_almoxarifado.controller;

import com.industria.sistema_almoxarifado.model.Setor;
import com.industria.sistema_almoxarifado.service.SetorService;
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
    public ResponseEntity<Setor> salvar(@RequestBody Setor setor){
        setor.setId(null);
        Setor novoSetor=setorService.salvar(setor);
        return ResponseEntity.status(201).body(novoSetor);
    }

    @GetMapping

    public ResponseEntity<List<Setor>> listarAtivos(){
        List<Setor> setores=setorService.listarAtivos();
        return ResponseEntity.ok(setores);
    }
    @GetMapping("/{id}")
    // esse @pathvariable guarda o ID que o ususario mandar la no http
    public ResponseEntity<Setor> buscarPorId(@PathVariable Integer id) {
        Setor setor= setorService.buscarPorId(id);
        return ResponseEntity.ok(setor);
    }
    @PutMapping("/{id}")
    public ResponseEntity<Setor> atualizar(@PathVariable Integer id,@RequestBody Setor setor){
        setorService.buscarPorId(id);
        setor.setId(id);
        Setor setorAtualizado=setorService.salvar(setor);
        return ResponseEntity.ok(setorAtualizado);
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Void> inativar(@PathVariable Integer id){
        setorService.inativar(id);
            return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reativar")
        public ResponseEntity<Void> reativar(@PathVariable Integer id){
            setorService.reativar(id);
            return ResponseEntity.noContent().build();
        }
    }


