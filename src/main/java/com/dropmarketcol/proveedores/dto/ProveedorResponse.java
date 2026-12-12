package com.dropmarketcol.proveedores.dto;

public record ProveedorResponse(
        Long id,
        String razonSocial,
        String nit,
        String contacto,
        String correo,
        String telefono,
        String direccion,
        String ciudad,
        Boolean estado
) {}