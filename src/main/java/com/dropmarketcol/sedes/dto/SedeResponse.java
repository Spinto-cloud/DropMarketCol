package com.dropmarketcol.sedes.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SedeResponse {

    private Long id;
    private String nombre;
    private String ciudad;
    private String direccion;
    private String telefono;
    private Boolean estado;
}