package com.dropmarketcol.pedidos.entity;

import com.dropmarketcol.bodegas.entity.Bodega;
import com.dropmarketcol.enums.EstadoAbastecimiento;
import com.dropmarketcol.enums.TipoAbastecimiento;
import com.dropmarketcol.proveedores.entity.Proveedor;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "abastecimiento_pedido")
@Getter
@Setter
@NoArgsConstructor
public class AbastecimientoPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "detalle_pedido_id", nullable = false)
    private DetallePedido detallePedido;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_abastecimiento", nullable = false)
    private TipoAbastecimiento tipoAbastecimiento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_id")
    private Bodega bodega;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proveedor_id")
    private Proveedor proveedor;

    @Column(nullable = false)
    private Integer cantidad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoAbastecimiento estado;

    @Column(name = "fecha_creacion",
            insertable = false,
            updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;
}