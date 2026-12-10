package com.dropmarketcol.usuarios.dto;

import com.dropmarketcol.enums.EstadoUsuario;

public class UsuarioResponse {

    private Long id;
    private String nombre;
    private String correo;
    private EstadoUsuario estado;
    private String rol;
    private String sede;

    public UsuarioResponse(
            Long id,
            String nombre,
            String correo,
            EstadoUsuario estado,
            String rol,
            String sede) {

        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.estado = estado;
        this.rol = rol;
        this.sede = sede;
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

    public EstadoUsuario getEstado() {
        return estado;
    }

    public String getRol() {
        return rol;
    }

    public String getSede() {
        return sede;
    }
}
