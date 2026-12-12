package com.dropmarketcol.categorias.repository;

import com.dropmarketcol.categorias.entity.CategoriaProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoriaProductoRepository
        extends JpaRepository<CategoriaProducto, Long> {

    boolean existsByNombreIgnoreCase(String nombre);
}
