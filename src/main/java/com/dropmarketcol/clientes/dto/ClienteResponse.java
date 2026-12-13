package com.dropmarketcol.clientes.dto;

import java.time.LocalDateTime;

public class ClienteResponse {

    private Long id;
    private String nombre;
    private String correo;
    private String telefono;
    private String direccion;
    private String ciudad;
    private LocalDateTime fechaCreacion;

    public ClienteResponse() {
    }

    public ClienteResponse(
            Long id,
            String nombre,
            String correo,
            String telefono,
            String direccion,
            String ciudad,
            LocalDateTime fechaCreacion) {

        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.fechaCreacion = fechaCreacion;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getCiudad() {
        return ciudad;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
}