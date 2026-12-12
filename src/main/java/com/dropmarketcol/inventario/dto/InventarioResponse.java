package com.dropmarketcol.inventario.dto;

public record InventarioResponse(
        Long id,
        Long productoId,
        String producto,
        String sku,
        Long bodegaId,
        String bodega,
        Integer stockActual,
        Integer stockMinimo,
        Integer stockReservado,
        Integer stockDisponible
) {}