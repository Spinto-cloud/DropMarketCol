package com.dropmarketcol.auditoria.controller;

import com.dropmarketcol.auditoria.dto.AuditoriaResponse;
import com.dropmarketcol.auditoria.service.AuditoriaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auditoria")
@PreAuthorize("hasRole('ADMIN')")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    public ResponseEntity<List<AuditoriaResponse>> listarTodos() {
        return ResponseEntity.ok(auditoriaService.listarTodos());
    }

    @GetMapping("/modulo/{modulo}")
    public ResponseEntity<List<AuditoriaResponse>> buscarPorModulo(
            @PathVariable String modulo) {
        return ResponseEntity.ok(auditoriaService.buscarPorModulo(modulo));
    }

    @GetMapping("/accion/{accion}")
    public ResponseEntity<List<AuditoriaResponse>> buscarPorAccion(
            @PathVariable String accion) {
        return ResponseEntity.ok(auditoriaService.buscarPorAccion(accion));
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<AuditoriaResponse>> buscarPorUsuario(
            @PathVariable Long usuarioId) {
        return ResponseEntity.ok(auditoriaService.buscarPorUsuario(usuarioId));
    }
}