package com.dropmarketcol.movimientos.entity;

import com.dropmarketcol.bodegas.entity.Bodega;
import com.dropmarketcol.enums.TipoMovimiento;
import com.dropmarketcol.productos.entity.Producto;
import com.dropmarketcol.usuarios.entity.Usuario;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "movimiento",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_movimiento_clave_solicitud",
                        columnNames = "clave_solicitud"
                )
        }
)
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_origen_id")
    private Bodega bodegaOrigen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_destino_id")
    private Bodega bodegaDestino;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false)
    private TipoMovimiento tipo;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    @Column(name = "observacion", length = 250)
    private String observacion;

    @Column(
            name = "fecha",
            nullable = false,
            insertable = false,
            updatable = false
    )
    private LocalDateTime fecha;

    @Column(
            name = "clave_solicitud",
            length = 100,
            unique = true
    )
    private String claveSolicitud;

    // CONSTRUCTOR VACÍO

    public Movimiento() {
    }

    // GETTERS Y SETTERS

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public Bodega getBodegaOrigen() {
        return bodegaOrigen;
    }

    public void setBodegaOrigen(Bodega bodegaOrigen) {
        this.bodegaOrigen = bodegaOrigen;
    }

    public Bodega getBodegaDestino() {
        return bodegaDestino;
    }

    public void setBodegaDestino(Bodega bodegaDestino) {
        this.bodegaDestino = bodegaDestino;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimiento tipo) {
        this.tipo = tipo;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getClaveSolicitud() {
        return claveSolicitud;
    }

    public void setClaveSolicitud(String claveSolicitud) {
        this.claveSolicitud = claveSolicitud;
    }
}