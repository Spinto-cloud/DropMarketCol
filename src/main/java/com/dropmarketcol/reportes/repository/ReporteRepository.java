package com.dropmarketcol.reportes.repository;

import com.dropmarketcol.pedidos.entity.Pedido;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.math.BigDecimal;

public interface ReporteRepository extends Repository<Pedido, Long> {

    // ==========================================
    // 1. RESUMEN DE PEDIDOS
    // ==========================================

    @Query(value = "SELECT COUNT(*) FROM pedido", nativeQuery = true)
    Long contarPedidos();

    @Query(value = """
            SELECT COUNT(*)
            FROM pedido
            WHERE estado = 'PENDIENTE'
            """, nativeQuery = true)
    Long contarPedidosPendientes();

    @Query(value = """
            SELECT COUNT(*)
            FROM pedido
            WHERE estado = 'CONFIRMADO'
            """, nativeQuery = true)
    Long contarPedidosConfirmados();

    @Query(value = """
            SELECT COUNT(*)
            FROM pedido
            WHERE estado = 'EN_PROCESO'
            """, nativeQuery = true)
    Long contarPedidosEnProceso();

    @Query(value = """
            SELECT COUNT(*)
            FROM pedido
            WHERE estado = 'DESPACHADO'
            """, nativeQuery = true)
    Long contarPedidosDespachados();

    @Query(value = """
            SELECT COUNT(*)
            FROM pedido
            WHERE estado = 'ENTREGADO'
            """, nativeQuery = true)
    Long contarPedidosEntregados();

    @Query(value = """
            SELECT COUNT(*)
            FROM pedido
            WHERE estado = 'CANCELADO'
            """, nativeQuery = true)
    Long contarPedidosCancelados();


    // ==========================================
    // 2. RESUMEN DE VENTAS
    // ==========================================

    @Query(value = """
            SELECT COALESCE(SUM(total), 0)
            FROM pedido
            WHERE estado = 'ENTREGADO'
            """, nativeQuery = true)
    BigDecimal obtenerTotalVentas();

    @Query(value = """
            SELECT COALESCE(AVG(total), 0)
            FROM pedido
            WHERE estado = 'ENTREGADO'
            """, nativeQuery = true)
    BigDecimal obtenerValorPromedioPedido();


    // ==========================================
    // 3. RESUMEN DE INVENTARIO
    // ==========================================

    @Query(value = """
            SELECT COALESCE(SUM(stock_actual - stock_reservado), 0)
            FROM inventario
            """, nativeQuery = true)
    Long obtenerUnidadesDisponibles();

    @Query(value = """
            SELECT COUNT(DISTINCT producto_id)
            FROM inventario
            WHERE stock_actual - stock_reservado <= stock_minimo
            """, nativeQuery = true)
    Long contarProductosConStockBajo();

    @Query(value = """
            SELECT COUNT(*)
            FROM producto
            WHERE estado = TRUE
            """, nativeQuery = true)
    Long contarProductosActivos();


    // ==========================================
    // 4. RESUMEN DE PROVEEDORES
    // ==========================================

    @Query(value = """
            SELECT COUNT(*)
            FROM proveedor
            """, nativeQuery = true)
    Long contarProveedores();

    @Query(value = """
            SELECT COUNT(*)
            FROM proveedor
            WHERE estado = TRUE
            """, nativeQuery = true)
    Long contarProveedoresActivos();
}