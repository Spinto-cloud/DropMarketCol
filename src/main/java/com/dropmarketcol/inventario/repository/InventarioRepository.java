package com.dropmarketcol.inventario.repository;

import com.dropmarketcol.inventario.entity.Inventario;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface InventarioRepository
        extends JpaRepository<Inventario, Long> {

    List<Inventario> findByProductoId(Long productoId);

    List<Inventario> findByBodegaId(Long bodegaId);

    Optional<Inventario> findByProductoIdAndBodegaId(
            Long productoId,
            Long bodegaId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT i
            FROM Inventario i
            WHERE i.producto.id = :productoId
            AND i.bodega.id = :bodegaId
            """)
    Optional<Inventario> buscarParaActualizar(
            @Param("productoId") Long productoId,
            @Param("bodegaId") Long bodegaId
    );
}