package com.dropmarketcol.proveedores.repository;

import com.dropmarketcol.proveedores.entity.ProductoProveedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoProveedorRepository
        extends JpaRepository<ProductoProveedor, Long> {

    List<ProductoProveedor> findByEstadoTrue();

    List<ProductoProveedor> findByProveedorId(Long proveedorId);

    List<ProductoProveedor> findByProductoId(Long productoId);

    boolean existsByProductoIdAndProveedorId(
            Long productoId,
            Long proveedorId
    );
}