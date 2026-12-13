package com.dropmarketcol.pedidos.repository;

import com.dropmarketcol.pedidos.entity.AbastecimientoPedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AbastecimientoPedidoRepository
        extends JpaRepository<AbastecimientoPedido, Long> {

    List<AbastecimientoPedido> findByDetallePedidoId(Long detallePedidoId);

    List<AbastecimientoPedido> findByEstado(
            com.dropmarketcol.enums.EstadoAbastecimiento estado
    );

    List<AbastecimientoPedido> findByDetallePedidoPedidoId(Long pedidoId);
}