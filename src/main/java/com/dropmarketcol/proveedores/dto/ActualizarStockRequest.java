package com.dropmarketcol.proveedores.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ActualizarStockRequest(

        @NotNull
        @Min(0)
        Integer stockReportado,

        @Size(max = 200)
        String observacion
) {}