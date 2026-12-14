package com.dropmarketcol.auditoria.service;

import com.dropmarketcol.auditoria.dto.AuditoriaResponse;
import com.dropmarketcol.auditoria.entity.Auditoria;
import com.dropmarketcol.auditoria.repository.AuditoriaRepository;
import com.dropmarketcol.usuarios.entity.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;
    private final EntityManager entityManager;

    public AuditoriaService(
            AuditoriaRepository auditoriaRepository,
            EntityManager entityManager) {
        this.auditoriaRepository = auditoriaRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public Auditoria registrar(
            Long usuarioId,
            String modulo,
            String accion,
            String descripcion,
            String ipOrigen) {

        Auditoria auditoria = new Auditoria();

        if (usuarioId != null) {
            Usuario usuario = entityManager.find(Usuario.class, usuarioId);

            if (usuario == null) {
                throw new EntityNotFoundException(
                        "No existe el usuario con ID: " + usuarioId
                );
            }

            auditoria.setUsuario(usuario);
        }

        auditoria.setModulo(modulo);
        auditoria.setAccion(accion);
        auditoria.setDescripcion(descripcion);
        auditoria.setIpOrigen(ipOrigen);

        return auditoriaRepository.save(auditoria);
    }

    @Transactional(readOnly = true)
    public List<AuditoriaResponse> listarTodos() {
        return auditoriaRepository.findAllByOrderByFechaDesc()
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AuditoriaResponse> buscarPorModulo(String modulo) {
        return auditoriaRepository.findByModulo(modulo)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AuditoriaResponse> buscarPorAccion(String accion) {
        return auditoriaRepository.findByAccion(accion)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AuditoriaResponse> buscarPorUsuario(Long usuarioId) {
        return auditoriaRepository.findByUsuarioId(usuarioId)
                .stream()
                .map(this::convertir)
                .toList();
    }

    private AuditoriaResponse convertir(Auditoria auditoria) {

        Long usuarioId = null;
        String usuarioNombre = null;

        if (auditoria.getUsuario() != null) {
            usuarioId = auditoria.getUsuario().getId();
            usuarioNombre = auditoria.getUsuario().getNombre();
        }

        return new AuditoriaResponse(
                auditoria.getId(),
                usuarioId,
                usuarioNombre,
                auditoria.getModulo(),
                auditoria.getAccion(),
                auditoria.getDescripcion(),
                auditoria.getFecha(),
                auditoria.getIpOrigen()
        );
    }
}