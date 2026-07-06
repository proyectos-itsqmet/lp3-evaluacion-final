package com.lp3_evaluacion_final.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.lp3_evaluacion_final.model.Paciente;
import com.lp3_evaluacion_final.repository.PacienteRepository;

/**
 * Business logic for Paciente. Same simple approach as MedicoService: ResponseStatusException
 * for not-found, constructor injection, and @Transactional on write methods.
 */
@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;

    public PacienteService(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    @Transactional(readOnly = true)
    public List<Paciente> listarTodos() {
        return pacienteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Paciente obtenerPorId(Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Paciente no encontrado con id " + id));
    }

    @Transactional
    public Paciente crear(Paciente paciente) {
        return pacienteRepository.save(paciente);
    }

    @Transactional
    public Paciente actualizar(Long id, Paciente datos) {
        Paciente existente = obtenerPorId(id);
        // Copy incoming fields onto the managed entity so JPA issues an UPDATE.
        existente.setNombre(datos.getNombre());
        existente.setApellido(datos.getApellido());
        existente.setCedula(datos.getCedula());
        existente.setTelefono(datos.getTelefono());
        return pacienteRepository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        Paciente existente = obtenerPorId(id);
        pacienteRepository.delete(existente);
    }

    @Transactional(readOnly = true)
    public List<Paciente> buscarPorNombre(String nombre) {
        return pacienteRepository.findByNombreContainingIgnoreCase(nombre);
    }
}
