package com.dropmarketcol.proveedores.dto;

import java.time.LocalDateTime;

public record HistorialStockResponse(
        Long id,
        Long productoProveedorId,
        Integer stockReportado,
        LocalDateTime fechaReporte,
        String observacion
) {}