package com.industria.sistema_almoxarifado.repository;

import com.industria.sistema_almoxarifado.model.Insumo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InsumoRepository extends JpaRepository<Insumo, Integer> {

    List<Insumo> findByAtivoTrue();
}