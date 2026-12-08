package com.industria.sistema_almoxarifado.repository;

import com.industria.sistema_almoxarifado.enums.TipoMovimentacao;
import com.industria.sistema_almoxarifado.model.Movimentacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Integer> {

    List<Movimentacao> findByInsumoId(Integer insumoId);

    boolean existsByInsumo_Id(Integer insumoId);

    boolean existsBySetor_Id(Integer setorId);

    @Query("""
        SELECT m FROM Movimentacao m
        WHERE (:insumoId IS NULL OR m.insumo.id = :insumoId)
          AND (:setorId IS NULL OR m.setor.id = :setorId)
          AND (:usuarioId IS NULL OR m.usuario.id = :usuarioId)
          AND (:tipo IS NULL OR m.tipo = :tipo)
          AND (:dataInicio IS NULL OR m.dataMovimentacao >= :dataInicio)
          AND (:dataFim IS NULL OR m.dataMovimentacao <= :dataFim)
        ORDER BY m.dataRegistro DESC, m.id DESC
    """)
    List<Movimentacao> buscarComFiltros(
            @Param("insumoId") Integer insumoId,
            @Param("setorId") Integer setorId,
            @Param("usuarioId") Integer usuarioId,
            @Param("tipo") TipoMovimentacao tipo,
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataFim") LocalDate dataFim
    );
}