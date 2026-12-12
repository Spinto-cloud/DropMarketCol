package com.dropmarketcol.bodegas.repository;

import com.dropmarketcol.bodegas.entity.Bodega;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BodegaRepository extends JpaRepository<Bodega, Long> {

    List<Bodega> findByEstadoTrue();

    List<Bodega> findBySedeId(Long sedeId);
}