package com.dropmarketcol.usuarios.dto;

import jakarta.validation.constraints.NotNull;

public class AprobacionUsuarioRequest {
    @NotNull(message = "Debe indicar el resultado de la solicitud")
    private Boolean aprobado;

    public AprobacionUsuarioRequest() {
    }

    public Boolean getAprobado() {
        return aprobado;
    }

    public void setAprobado(Boolean aprobado) {
        this.aprobado = aprobado;
    }
}
