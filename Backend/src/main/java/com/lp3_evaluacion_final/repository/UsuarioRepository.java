package com.lp3_evaluacion_final.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lp3_evaluacion_final.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);
}
