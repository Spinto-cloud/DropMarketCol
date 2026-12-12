package com.dropmarketcol.bodegas.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class BodegaResponse {

    private Long id;
    private String nombre;
    private String ciudad;
    private String direccion;
    private BigDecimal capacidad;
    private Long encargadoId;
    private String encargadoNombre;
    private Long sedeId;
    private String sedeNombre;
    private Boolean estado;
}