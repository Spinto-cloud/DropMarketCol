package com.dropmarketcol.sedes.repository;

import com.dropmarketcol.sedes.entity.Sede;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SedeRepository extends JpaRepository<Sede, Long> {

    List<Sede> findByEstadoTrue();

}
