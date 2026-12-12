package com.dropmarketcol.movimientos.dto;

import com.dropmarketcol.enums.TipoMovimiento;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MovimientoRequest(

        @NotNull
        Long productoId,

        Long bodegaOrigenId,

        Long bodegaDestinoId,

        @NotNull
        TipoMovimiento tipo,

        @NotNull
        @Min(1)
        Integer cantidad,

        @Size(max = 250)
        String observacion

) {}