package com.dropmarketcol.auditoria.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuditoriaResponse {

    private Long id;
    private Long usuarioId;
    private String usuarioNombre;
    private String modulo;
    private String accion;
    private String descripcion;
    private LocalDateTime fecha;
    private String ipOrigen;
}