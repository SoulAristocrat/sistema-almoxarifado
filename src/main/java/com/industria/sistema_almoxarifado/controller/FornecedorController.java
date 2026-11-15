package com.industria.sistema_almoxarifado.controller;
import com.industria.sistema_almoxarifado.model.Fornecedor;
import com.industria.sistema_almoxarifado.service.Fornecedor;
import org.springframework.web.bind.annotation;
import java.util.list;
import org.springframework.http.ResponseEntity;
  @RestController
  @RequestMapping("/api/fornecedores")
public class FornecedorController {
  //conectando o controller ao service
  private final FornecedorService fornecedorService;
  public FoorncedorController(FornecedorService fornecedorService){
    this.fornecedorService=fornecedorService;
  }
  @PostMapping
public ResponseEntity<Fornecedor> salvar(
        @RequestBody Fornecedor fornecedor) {
    Fornecedor novoFornecedor = fornecedorService.salvar(fornecedor);
    return ResponseEntity.status(201).body(novoFornecedor);
}
 @GetMapping
public ResponseEntity<List<Fornecedor>> listarTodos() {
    List<Fornecedor> fornecedores = fornecedorService.listarTodos();
    return ResponseEntity.ok(fornecedores);
}
  @GetMapping
public ResponseEntity<List<Fornecedor>> listarTodos() {
    List<Fornecedor> fornecedores = fornecedorService.listarTodos();
    return ResponseEntity.ok(fornecedor);
}
  @PutMapping("/{id}")
public ResponseEntity<Fornecedor> atualizar(
        @PathVariable Integer id,
        @RequestBody Fornecedor fornecedor) {
  fornecedorService.buscarPorId(id);
    fornecedor.setId(id);
    Fornecedor fornecedorAtualizado = fornecedorService.salvar(fornecedor);
  
    return ResponseEntity.ok(fornecedorAtualizado);
   }
  @PatchMapping("/{id}/inativar")
public ResponseEntity<Void> inativar(@PathVariable Integer id) {

    fornecedorService.inativar(id);
    return ResponseEntity.noContent().build();
  }
    @PatchMapping("/{id}/reativar")
public ResponseEntity<Void> reativar(@PathVariable Integer id) {
    fornecedorService.reativar(id);

    return ResponseEntity.noContent().build();
}
      @DeleteMapping("/{id}")
public void excluir(Integer id) {

    Fornecedor fornecedor = buscarPorId(id);

    if ('" fornecedor possui insumos associados") {
        fornecedor.setAtivo(false);
        fornecedorRepository.save(fornecedor);
    } else {
        fornecedorRepository.delete(fornecedor);
    }
}
  
}
