package com.industria.sistema_almoxarifado.repository;

import com.industria.sistema_almoxarifado.model.Movimentacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Integer> {

    List<Movimentacao> findByInsumoId(Integer insumoId);
    
    boolean existsByInsumo_Id(Integer insumoId);
}
