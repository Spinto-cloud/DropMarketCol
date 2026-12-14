package com.dropmarketcol.pagos.repository;

import com.dropmarketcol.pagos.entity.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {

    List<Pago> findByPedidoId(Long pedidoId);

    List<Pago> findByEstado(String estado);

    List<Pago> findAllByOrderByFechaPagoDesc();

    boolean existsByPedidoId(Long pedidoId);
}