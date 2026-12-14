package com.dropmarketcol.reportes.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {

    // RESUMEN DE PEDIDOS
    private Long totalPedidos;
    private Long pedidosPendientes;
    private Long pedidosConfirmados;
    private Long pedidosEnProceso;
    private Long pedidosDespachados;
    private Long pedidosEntregados;
    private Long pedidosCancelados;

    // RESUMEN DE VENTAS
    private BigDecimal totalVentas;
    private BigDecimal valorPromedioPedido;

    // RESUMEN DE INVENTARIO
    private Long unidadesDisponibles;
    private Long productosConStockBajo;
    private Long productosActivos;

    // RESUMEN DE PROVEEDORES
    private Long totalProveedores;
    private Long proveedoresActivos;
}