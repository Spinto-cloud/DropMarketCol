package com.dropmarketcol.productos.dto;

import com.dropmarketcol.enums.ModalidadProducto;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ProductoResponse {

    private Long id;
    private String nombre;
    private String descripcion;
    private String sku;
    private Long categoriaId;
    private String categoriaNombre;
    private BigDecimal precioVenta;
    private ModalidadProducto modalidad;
    private Boolean estado;
    private LocalDateTime fechaCreacion;
}