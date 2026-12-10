package com.dropmarketcol.usuarios.service;

import com.dropmarketcol.usuarios.entity.Rol;
import com.dropmarketcol.usuarios.entity.Usuario;
import com.dropmarketcol.usuarios.repository.RolRepository;
import com.dropmarketcol.usuarios.repository.UsuarioRepository;
import com.dropmarketcol.sedes.entity.Sede;
import com.dropmarketcol.sedes.repository.SedeRepository;
import com.dropmarketcol.exception.CorreoDuplicadoException;
import com.dropmarketcol.enums.EstadoUsuario;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final SedeRepository sedeRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            SedeRepository sedeRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.sedeRepository = sedeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarUsuariosPendientes() {
        return usuarioRepository.findByEstado(
                EstadoUsuario.PENDIENTE
        );
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo);
    }

    public Usuario registrarUsuario(
            String nombre,
            String correo,
            String password,
            Long sedeId) {

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new CorreoDuplicadoException(
                    "El correo electrónico ya está registrado."
            );
        }

        Rol rolEmpleado = rolRepository.findByNombre("EMPLEADO")
                .orElseThrow(() -> new IllegalStateException(
                        "No existe el rol EMPLEADO."
                ));

        if (sedeId == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar una sede."
            );
        }

        Sede sede = sedeRepository.findById(sedeId)
                .filter(s -> Boolean.TRUE.equals(s.getEstado()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "La sede no existe o está inactiva."
                ));

        Usuario usuario = new Usuario();

        usuario.setNombre(nombre);
        usuario.setCorreo(correo);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setEstado(
                com.dropmarketcol.enums.EstadoUsuario.PENDIENTE
        );
        usuario.setRol(rolEmpleado);
        usuario.setSede(sede);

        return usuarioRepository.save(usuario);
    }

    public Usuario aprobarORechazarUsuario(
            Long id,
            Boolean aprobado,
            Usuario administrador) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El usuario no existe."
        ));

        if (usuario.getEstado() != EstadoUsuario.PENDIENTE) {
            throw new IllegalArgumentException(
                    "Solo  se pueden aprobar o rechazar usuarios pendientes."
            );
        }

        if (administrador == null) {
            throw new IllegalArgumentException(
                    "No se encontró el administrador."
            );
        }

        if (Boolean.TRUE.equals(aprobado)) {
            usuario.setEstado(EstadoUsuario.ACTIVO);
        } else {
            usuario.setEstado(EstadoUsuario.RECHAZADO);
        }

        usuario.setAprobadoPor(administrador);
        usuario.setFechaAprobacion(
                java.time.LocalDateTime.now()
        );

        return usuarioRepository.save(usuario);
    }
}
