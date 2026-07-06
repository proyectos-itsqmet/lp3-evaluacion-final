package com.lp3_evaluacion_final.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lp3_evaluacion_final.model.Paciente;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    List<Paciente> findByNombreContainingIgnoreCase(String texto);
}
