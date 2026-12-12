package com.dropmarketcol.movimientos.dto;

import com.dropmarketcol.enums.TipoMovimiento;

import java.time.LocalDateTime;

public record MovimientoResponse(

        Long id,
        Long productoId,
        String producto,
        String sku,
        Long bodegaOrigenId,
        String bodegaOrigen,
        Long bodegaDestinoId,
        String bodegaDestino,
        Long usuarioId,
        String usuario,
        TipoMovimiento tipo,
        Integer cantidad,
        String observacion,
        LocalDateTime fecha

) {}