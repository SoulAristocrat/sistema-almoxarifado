package com.industria.sistema_almoxarifado.repository;

import com.industria.sistema_almoxarifado.model.Setor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SetorRepository extends JpaRepository<Setor, Integer> {

    Optional<Setor> findByNome(String nome);

    Boolean existsByNome(String nome);

    List<Setor> findByAtivoTrue();
}