package com.dropmarketcol.inventario.entity;

import com.dropmarketcol.bodegas.entity.Bodega;
import com.dropmarketcol.productos.entity.Producto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "inventario",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_inventario_producto_bodega",
                columnNames = {"producto_id", "bodega_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_id", nullable = false)
    private Bodega bodega;

    @Column(name = "stock_actual", nullable = false)
    private Integer stockActual = 0;

    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo = 0;

    @Column(name = "stock_reservado", nullable = false)
    private Integer stockReservado = 0;
}