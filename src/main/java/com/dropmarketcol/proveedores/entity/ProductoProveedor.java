package com.dropmarketcol.proveedores.entity;

import com.dropmarketcol.productos.entity.Producto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "producto_proveedor",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_producto_proveedor",
                        columnNames = {"producto_id", "proveedor_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class ProductoProveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proveedor_id", nullable = false)
    private Proveedor proveedor;

    @Column(name = "sku_proveedor", length = 60)
    private String skuProveedor;

    @Column(name = "costo_compra", nullable = false, precision = 12, scale = 2)
    private BigDecimal costoCompra;

    @Column(name = "stock_informado", nullable = false)
    private Integer stockInformado = 0;

    @Column(name = "stock_reservado", nullable = false)
    private Integer stockReservado = 0;

    @Column(name = "fecha_actualizacion_stock")
    private LocalDateTime fechaActualizacionStock;

    @Column(name = "tiempo_entrega_dias")
    private Integer tiempoEntregaDias;

    @Column(nullable = false)
    private Boolean estado = true;
}