package com.industria.sistema_almoxarifado.controller;
import com.industria.sistema_almoxarifado.model.Fornecedor;
import com.industria.sistema_almoxarifado.service.FornecedorService;
import org.springframework.web.bind.annotation;
import java.util.List;
import org.springframework.http.ResponseEntity;
  @RestController
  @RequestMapping("/api/fornecedores")
public class FornecedorController {
  //conectando o controller ao service
  private final FornecedorService fornecedorService;
  public FornecedorController(FornecedorService fornecedorService){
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
  @GetMapping("/{id}")
    public ResponseEntity<Fornecedor> buscarPorId(@PathVariable Integer id) {
        Fornecedor fornecedor = fornecedorService.buscarPorId(id);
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
  @Transactional
  @PatchMapping("/{id}/inativar")
public ResponseEntity<Void> inativar(@PathVariable Integer id) {

    fornecedorService.inativar(id);
    return ResponseEntity.noContent().build();
  }
  @Transactional
    @PatchMapping("/{id}/reativar")
public ResponseEntity<Void> reativar(@PathVariable Integer id) {
    fornecedorService.reativar(id);

    return ResponseEntity.noContent().build();
}
  @Transactional
@DeleteMapping("/{id}")
public ResponseEntity<Void> excluir(@PathVariable Integer id) {
    fornecedorService.excluir(id);

    return ResponseEntity.noContent().build();
}
  
}
