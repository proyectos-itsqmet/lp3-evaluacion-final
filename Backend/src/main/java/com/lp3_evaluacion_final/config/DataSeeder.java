package com.lp3_evaluacion_final.config;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.lp3_evaluacion_final.model.Consulta;
import com.lp3_evaluacion_final.model.Medico;
import com.lp3_evaluacion_final.model.Paciente;
import com.lp3_evaluacion_final.model.Perfil;
import com.lp3_evaluacion_final.model.Rol;
import com.lp3_evaluacion_final.model.Usuario;
import com.lp3_evaluacion_final.repository.ConsultaRepository;
import com.lp3_evaluacion_final.repository.MedicoRepository;
import com.lp3_evaluacion_final.repository.PacienteRepository;
import com.lp3_evaluacion_final.repository.UsuarioRepository;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;
    private final ConsultaRepository consultaRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UsuarioRepository usuarioRepository,
                      MedicoRepository medicoRepository,
                      PacienteRepository pacienteRepository,
                      ConsultaRepository consultaRepository,
                      PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.medicoRepository = medicoRepository;
        this.pacienteRepository = pacienteRepository;
        this.consultaRepository = consultaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }

        usuarioRepository.save(nuevoUsuario("admin", "admin123", "Administrador", Rol.ADMIN));
        usuarioRepository.save(nuevoUsuario("user", "user123", "Usuario Lector", Rol.USER));

        Medico cardiologo = medicoRepository.save(nuevoMedico("Ana", "Gómez", "0102030405",
                nuevoPerfil("0991112233", "ana.gomez@medicare.com", "Cardiología")));
        Medico pediatra = medicoRepository.save(nuevoMedico("Luis", "Martínez", "0203040506",
                nuevoPerfil("0992223344", "luis.martinez@medicare.com", "Pediatría")));
        Medico dermatologo = medicoRepository.save(nuevoMedico("Carla", "Ríos", "0304050607",
                nuevoPerfil("0993334455", "carla.rios@medicare.com", "Dermatología")));

        Paciente pacienteUno = pacienteRepository.save(
                nuevoPaciente("María", "Andrade", "1712345678", "0987654321"));
        Paciente pacienteDos = pacienteRepository.save(
                nuevoPaciente("Jorge", "Salinas", "1723456789", "0976543210"));
        Paciente pacienteTres = pacienteRepository.save(
                nuevoPaciente("Andrea", "Vera", "1734567890", "0965432109"));

        consultaRepository.save(nuevaConsulta(LocalDate.of(2026, 1, 10),
                "Chequeo cardíaco de rutina", "Presión arterial normal", cardiologo, pacienteUno));
        consultaRepository.save(nuevaConsulta(LocalDate.of(2026, 2, 5),
                "Control pediátrico", "Desarrollo adecuado", pediatra, pacienteDos));
        consultaRepository.save(nuevaConsulta(LocalDate.of(2026, 3, 3),
                "Revisión de lunares", null, dermatologo, pacienteTres));
        consultaRepository.save(nuevaConsulta(LocalDate.of(2026, 3, 20),
                "Dolor en el pecho", "Se solicitan exámenes", cardiologo, pacienteDos));
    }

    private Usuario nuevoUsuario(String username, String rawPassword, String nombre, Rol rol) {
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setNombre(nombre);
        u.setRol(rol);
        u.setEnabled(true);
        return u;
    }

    private Perfil nuevoPerfil(String telefono, String email, String especialidad) {
        Perfil p = new Perfil();
        p.setTelefono(telefono);
        p.setEmail(email);
        p.setEspecialidad(especialidad);
        return p;
    }

    private Medico nuevoMedico(String nombre, String apellido, String cedula, Perfil perfil) {
        Medico m = new Medico();
        m.setNombre(nombre);
        m.setApellido(apellido);
        m.setCedula(cedula);
        m.setPerfil(perfil);
        return m;
    }

    private Paciente nuevoPaciente(String nombre, String apellido, String cedula, String telefono) {
        Paciente p = new Paciente();
        p.setNombre(nombre);
        p.setApellido(apellido);
        p.setCedula(cedula);
        p.setTelefono(telefono);
        return p;
    }

    private Consulta nuevaConsulta(LocalDate fecha, String motivo, String diagnostico,
                                   Medico medico, Paciente paciente) {
        Consulta c = new Consulta();
        c.setFecha(fecha);
        c.setMotivo(motivo);
        c.setDiagnostico(diagnostico);
        c.setMedico(medico);
        c.setPaciente(paciente);
        return c;
    }
}
