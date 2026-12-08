package com.industria.sistema_almoxarifado.repository;

import com.industria.sistema_almoxarifado.model.Fornecedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FornecedorRepository extends JpaRepository<Fornecedor, Integer> {

    Optional<Fornecedor> findByCnpj(String cnpj);

    Boolean existsByCnpj(String cnpj);

    List<Fornecedor> findByAtivoTrue();

    List<Fornecedor> findAllByOrderByIdAsc();

    List<Fornecedor> findByAtivoTrueOrderByIdAsc();

    List<Fornecedor> findByAtivoFalseOrderByIdAsc();
}