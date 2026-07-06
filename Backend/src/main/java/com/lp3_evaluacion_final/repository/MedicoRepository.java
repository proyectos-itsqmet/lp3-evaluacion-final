package com.lp3_evaluacion_final.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lp3_evaluacion_final.model.Medico;

public interface MedicoRepository extends JpaRepository<Medico, Long> {

    List<Medico> findByPerfil_EspecialidadIgnoreCase(String especialidad);
}
