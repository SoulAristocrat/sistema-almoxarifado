package com.industria.sistema_almoxarifado.controller;
import com.industria.sistema_almoxarifado.model.Insumo;
import com.industria.sistema_almoxarifado.service.InsumoService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.List;

@RestController
@RequestMapping("/api/insumos")
public class InsumoController {

    private final InsumoService insumoService;

    public InsumoController(InsumoService insumoService) {
        this.insumoService = insumoService;
    }
@PostMapping
public ResponseEntity<Insumo> salvar(
        @RequestBody Insumo insumo) {
    insumo.setId(null);

    Insumo novoInsumo = insumoService.salvar(insumo);

    return ResponseEntity.status(201).body(novoInsumo);
}
  @GetMapping
public ResponseEntity<List<Insumo>> listarTodos() {

    List<Insumo> insumos = insumoService.listarAtivos();

    return ResponseEntity.ok(insumos);
}
  @GetMapping("/{id}")
public ResponseEntity<Insumo> buscarPorId(@PathVariable Integer id) {

    Insumo insumo = insumoService.buscarPorId(id);

    return ResponseEntity.ok(insumo);
}
  @GetMapping("/estoque-baixo")
public ResponseEntity<List<Insumo>> listarEstoqueBaixo() {

    List<Insumo> insumos = insumoService.listarEstoqueBaixo();

    return ResponseEntity.ok(insumos);
}
  @PutMapping("/{id}")
public ResponseEntity<Insumo> atualizar(
        @PathVariable Integer id,
        @RequestBody Insumo insumo) {
    insumo.setId(id);
    Insumo insumoAtualizado = insumoService.salvar(insumo);

    return ResponseEntity.ok(insumoAtualizado);
}
  @PatchMapping("/{id}/inativar")
public ResponseEntity<Void> inativar(@PathVariable Integer id) {
    insumoService.inativar(id);

    return ResponseEntity.noContent().build();
}
  @PatchMapping("/{id}/reativar")
public ResponseEntity<Void> reativar(@PathVariable Integer id) {
    insumoService.reativar(id);

    return ResponseEntity.noContent().build();
}

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        insumoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
