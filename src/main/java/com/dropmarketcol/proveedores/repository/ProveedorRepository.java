package com.dropmarketcol.proveedores.repository;

import com.dropmarketcol.proveedores.entity.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {

    List<Proveedor> findByEstadoTrue();

    Optional<Proveedor> findByNit(String nit);

    boolean existsByNit(String nit);
}