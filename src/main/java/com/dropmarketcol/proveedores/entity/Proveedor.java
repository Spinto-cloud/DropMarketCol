package com.dropmarketcol.proveedores.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "proveedor")
@Getter
@Setter
@NoArgsConstructor
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "razon_social", nullable = false, length = 150)
    private String razonSocial;

    @Column(nullable = false, unique = true, length = 30)
    private String nit;

    @Column(length = 100)
    private String contacto;

    @Column(length = 120)
    private String correo;

    @Column(length = 25)
    private String telefono;

    @Column(length = 180)
    private String direccion;

    @Column(length = 80)
    private String ciudad;

    @Column(nullable = false)
    private Boolean estado = true;
}