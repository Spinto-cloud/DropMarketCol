package com.dropmarketcol.proveedores.repository;

import com.dropmarketcol.proveedores.entity.ProductoProveedor;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductoProveedorRepository
        extends JpaRepository<ProductoProveedor, Long> {

    List<ProductoProveedor> findByEstadoTrue();

    List<ProductoProveedor> findByProveedorId(Long proveedorId);

    List<ProductoProveedor> findByProductoId(Long productoId);

    boolean existsByProductoIdAndProveedorId(
            Long productoId,
            Long proveedorId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT pp
            FROM ProductoProveedor pp
            WHERE pp.producto.id = :productoId
            AND pp.estado = true
            AND pp.proveedor.estado = true
            ORDER BY pp.stockInformado DESC
            """)
    List<ProductoProveedor> buscarProveedoresDisponiblesParaActualizar(
            @Param("productoId") Long productoId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT pp
            FROM ProductoProveedor pp
            WHERE pp.id = :id
            """)
    Optional<ProductoProveedor> buscarPorIdParaActualizar(
            @Param("id") Long id
    );
}