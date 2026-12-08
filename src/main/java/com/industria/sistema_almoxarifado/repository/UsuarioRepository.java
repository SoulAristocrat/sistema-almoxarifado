package com.industria.sistema_almoxarifado.repository;

import com.industria.sistema_almoxarifado.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByLogin(String login);

    Boolean existsByLogin(String login);

    List<Usuario> findByAtivoTrue();

    List<Usuario> findAllByOrderByIdAsc();

    List<Usuario> findByAtivoTrueOrderByIdAsc();

    List<Usuario> findByAtivoFalseOrderByIdAsc();
}