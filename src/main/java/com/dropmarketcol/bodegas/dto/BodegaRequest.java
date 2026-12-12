package com.dropmarketcol.bodegas.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class BodegaRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100)
    private String nombre;

    @NotBlank(message = "La ciudad es obligatoria")
    @Size(max = 80)
    private String ciudad;

    @Size(max = 180)
    private String direccion;

    @DecimalMin(value = "0.0",
            message = "La capacidad no puede ser negativa")
    private BigDecimal capacidad;

    private Long encargadoId;

    @NotNull(message = "Debe seleccionar una sede")
    private Long sedeId;

    private Boolean estado = true;
}