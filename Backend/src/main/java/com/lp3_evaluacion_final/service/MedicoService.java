package com.lp3_evaluacion_final.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.lp3_evaluacion_final.model.Medico;
import com.lp3_evaluacion_final.repository.MedicoRepository;

/**
 * Business logic for Medico. OPTION 1 uses Spring's built-in ResponseStatusException for
 * "not found" cases instead of a custom GlobalExceptionHandler, to keep the project simple.
 */
@Service
public class MedicoService {

    private final MedicoRepository medicoRepository;

    // Constructor injection: explicit dependencies, easy to test, no field reflection.
    public MedicoService(MedicoRepository medicoRepository) {
        this.medicoRepository = medicoRepository;
    }

    @Transactional(readOnly = true)
    public List<Medico> listarTodos() {
        return medicoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Medico obtenerPorId(Long id) {
        return medicoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Médico no encontrado con id " + id));
    }

    @Transactional
    public Medico crear(Medico medico) {
        // Cascade on Medico.perfil saves the nested Perfil in the same transaction.
        return medicoRepository.save(medico);
    }

    @Transactional
    public Medico actualizar(Long id, Medico datos) {
        Medico existente = obtenerPorId(id);
        // Copy incoming fields onto the managed entity so JPA issues an UPDATE, not an INSERT.
        existente.setNombre(datos.getNombre());
        existente.setApellido(datos.getApellido());
        existente.setCedula(datos.getCedula());
        // Update the profile fields in place when a perfil is provided, preserving its id
        // (avoids orphaning the existing perfil row).
        if (datos.getPerfil() != null && existente.getPerfil() != null) {
            existente.getPerfil().setTelefono(datos.getPerfil().getTelefono());
            existente.getPerfil().setEmail(datos.getPerfil().getEmail());
            existente.getPerfil().setEspecialidad(datos.getPerfil().getEspecialidad());
        } else if (datos.getPerfil() != null) {
            existente.setPerfil(datos.getPerfil());
        }
        return medicoRepository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        Medico existente = obtenerPorId(id);
        medicoRepository.delete(existente);
    }

    @Transactional(readOnly = true)
    public List<Medico> buscarPorEspecialidad(String especialidad) {
        return medicoRepository.findByPerfil_EspecialidadIgnoreCase(especialidad);
    }
}
