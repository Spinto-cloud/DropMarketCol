package com.dropmarketcol.proveedores.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProveedorRequest(

        @NotBlank
        @Size(max = 150)
        String razonSocial,

        @NotBlank
        @Size(max = 30)
        String nit,

        @Size(max = 100)
        String contacto,

        @Email
        @Size(max = 120)
        String correo,

        @Size(max = 25)
        String telefono,

        @Size(max = 180)
        String direccion,

        @Size(max = 80)
        String ciudad,

        Boolean estado
) {}