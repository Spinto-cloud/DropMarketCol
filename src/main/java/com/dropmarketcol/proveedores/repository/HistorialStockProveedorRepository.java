package com.dropmarketcol.proveedores.repository;

import com.dropmarketcol.proveedores.entity.HistorialStockProveedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistorialStockProveedorRepository
        extends JpaRepository<HistorialStockProveedor, Long> {

    List<HistorialStockProveedor>
    findByProductoProveedorIdOrderByFechaReporteDesc(Long productoProveedorId);
}