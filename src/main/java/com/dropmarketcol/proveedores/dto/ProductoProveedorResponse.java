package com.dropmarketcol.proveedores.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductoProveedorResponse(
        Long id,
        Long productoId,
        String productoNombre,
        String productoSku,
        Long proveedorId,
        String proveedorNombre,
        String skuProveedor,
        BigDecimal costoCompra,
        Integer stockInformado,
        LocalDateTime fechaActualizacionStock,
        Integer tiempoEntregaDias,
        Boolean estado
) {}