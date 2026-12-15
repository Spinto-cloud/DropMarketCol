package com.dropmarketcol.auth.dto;

public record LoginResponse(
        String token,
        String tipo,
        String mensaje,
        Long usuarioId,
        String nombre,
        String correo,
        String rol,
        String estado
) {
}