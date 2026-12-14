package com.dropmarketcol.auditoria.repository;

import com.dropmarketcol.auditoria.entity.Auditoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {

    List<Auditoria> findByModulo(String modulo);

    List<Auditoria> findByAccion(String accion);

    List<Auditoria> findByUsuarioId(Long usuarioId);

    List<Auditoria> findAllByOrderByFechaDesc();
}