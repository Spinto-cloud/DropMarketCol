package com.dropmarketcol.movimientos.repository;

import com.dropmarketcol.movimientos.entity.Movimiento;
import com.dropmarketcol.enums.TipoMovimiento;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MovimientoRepository
        extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findByProductoId(Long productoId);

    List<Movimiento> findByTipo(TipoMovimiento tipo);

    List<Movimiento> findByUsuarioId(Long usuarioId);

    List<Movimiento> findAllByOrderByFechaDesc();

    // Consultar si una clave de solicitud ya existe
    boolean existsByClaveSolicitud(String claveSolicitud);

    // Recuperar el movimiento asociado a una clave
    Optional<Movimiento> findByClaveSolicitud(String claveSolicitud);
}