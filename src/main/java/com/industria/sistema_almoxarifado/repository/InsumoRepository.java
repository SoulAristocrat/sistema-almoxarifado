package com.industria.sistema_almoxarifado.repository;

import com.industria.sistema_almoxarifado.model.Insumo;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InsumoRepository extends JpaRepository<Insumo, Integer> {



    List<Insumo> findByAtivoTrue();

    // isso aqui e pra impedir as aberrações de serem nomeadas tipo " hineken "
    boolean existsByNomeIgnoreCase(String nome);

    // esse aqui e resenha, ele vai buscar os insumos ativos onde o saldo atual ou atingiu ou ta minimo
    @Query("SELECT i FROM Insumo i WHERE i.ativo = true AND i.quantidadeAtual <= i.estoqueMinimo")
    List<Insumo> buscarEstoqueAbaixoDoMinimo();

    Optional<Insumo> findByNomeIgnoreCase(String nome);

    // lock pessimista

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Insumo i WHERE i.id =:id")
    Optional<Insumo> buscarPorIdComLock(@Param("id")Integer id);

}
