package com.dropmarketcol.sedes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SedeRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100)
    private String nombre;

    @NotBlank(message = "La ciudad es obligatoria")
    @Size(max = 80)
    private String ciudad;

    @Size(max = 180)
    private String direccion;

    @Size(max = 20)
    private String telefono;

    private Boolean estado = true;
}