package com.dropmarketcol.categorias.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CategoriaProductoResponse {

    private Long id;
    private String nombre;
    private String descripcion;
    private Boolean estado;
}
