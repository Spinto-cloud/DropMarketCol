package com.dropmarketcol.reportes.service;

import com.dropmarketcol.reportes.dto.DashboardResponse;
import com.dropmarketcol.reportes.repository.ReporteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReporteService {

    private final ReporteRepository reporteRepository;

    public ReporteService(ReporteRepository reporteRepository) {
        this.reporteRepository = reporteRepository;
    }

    public DashboardResponse obtenerDashboard() {

        DashboardResponse dashboard = new DashboardResponse();

        // RESUMEN DE PEDIDOS
        dashboard.setTotalPedidos(reporteRepository.contarPedidos());
        dashboard.setPedidosPendientes(reporteRepository.contarPedidosPendientes());
        dashboard.setPedidosConfirmados(reporteRepository.contarPedidosConfirmados());
        dashboard.setPedidosEnProceso(reporteRepository.contarPedidosEnProceso());
        dashboard.setPedidosDespachados(reporteRepository.contarPedidosDespachados());
        dashboard.setPedidosEntregados(reporteRepository.contarPedidosEntregados());
        dashboard.setPedidosCancelados(reporteRepository.contarPedidosCancelados());

        // RESUMEN DE VENTAS
        dashboard.setTotalVentas(reporteRepository.obtenerTotalVentas());
        dashboard.setValorPromedioPedido(reporteRepository.obtenerValorPromedioPedido());

        // RESUMEN DE INVENTARIO
        dashboard.setUnidadesDisponibles(reporteRepository.obtenerUnidadesDisponibles());
        dashboard.setProductosConStockBajo(reporteRepository.contarProductosConStockBajo());
        dashboard.setProductosActivos(reporteRepository.contarProductosActivos());

        // RESUMEN DE PROVEEDORES
        dashboard.setTotalProveedores(reporteRepository.contarProveedores());
        dashboard.setProveedoresActivos(reporteRepository.contarProveedoresActivos());

        return dashboard;
    }
}