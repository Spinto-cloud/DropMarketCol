package com.dropmarketcol.pedidos.dto;

import com.dropmarketcol.pedidos.entity.EstadoPedido;

public class ActualizarEstadoPedidoRequest {

    private EstadoPedido estado;

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }
}