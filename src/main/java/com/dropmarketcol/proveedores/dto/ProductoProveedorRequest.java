package com.dropmarketcol.proveedores.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductoProveedorRequest(

        @NotNull
        Long productoId,

        @NotNull
        Long proveedorId,

        @Size(max = 60)
        String skuProveedor,

        @NotNull
        @DecimalMin("0.00")
        BigDecimal costoCompra,

        @NotNull
        @Min(0)
        Integer stockInformado,

        @Min(0)
        Integer tiempoEntregaDias,

        Boolean estado
) {}