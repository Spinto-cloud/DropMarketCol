package com.dropmarketcol.proveedores.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "historial_stock_proveedor")
@Getter
@Setter
@NoArgsConstructor
public class HistorialStockProveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_proveedor_id", nullable = false)
    private ProductoProveedor productoProveedor;

    @Column(name = "stock_reportado", nullable = false)
    private Integer stockReportado;

    @Column(name = "fecha_reporte", nullable = false, insertable = false, updatable = false)
    private LocalDateTime fechaReporte;

    @Column(length = 200)
    private String observacion;
}