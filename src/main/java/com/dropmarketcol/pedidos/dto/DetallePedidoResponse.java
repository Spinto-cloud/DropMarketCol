package com.dropmarketcol.pedidos.dto;

import com.dropmarketcol.pedidos.entity.ModalidadDespacho;

import java.math.BigDecimal;

public class DetallePedidoResponse {

    private Long id;
    private Long productoId;
    private String productoNombre;
    private String sku;
    private Integer cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;
    private ModalidadDespacho modalidadDespacho;

    public DetallePedidoResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public String getProductoNombre() {
        return productoNombre;
    }

    public void setProductoNombre(String productoNombre) {
        this.productoNombre = productoNombre;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public ModalidadDespacho getModalidadDespacho() {
        return modalidadDespacho;
    }

    public void setModalidadDespacho(ModalidadDespacho modalidadDespacho) {
        this.modalidadDespacho = modalidadDespacho;
    }
}