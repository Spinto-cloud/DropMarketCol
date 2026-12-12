package com.dropmarketcol.movimientos.controller;

import com.dropmarketcol.movimientos.dto.MovimientoRequest;
import com.dropmarketcol.movimientos.dto.MovimientoResponse;
import com.dropmarketcol.movimientos.service.MovimientoService;
import com.dropmarketcol.enums.TipoMovimiento;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movimientos")
public class MovimientoController {

    private final MovimientoService movimientoService;

    public MovimientoController(MovimientoService movimientoService) {
        this.movimientoService = movimientoService;
    }

    // ==========================================
    // LISTAR MOVIMIENTOS
    // ==========================================

    @GetMapping
    public ResponseEntity<List<MovimientoResponse>> listar() {

        return ResponseEntity.ok(movimientoService.listar());
    }

    // ==========================================
    // BUSCAR MOVIMIENTO POR ID
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<MovimientoResponse> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                movimientoService.buscarPorId(id));
    }

    // ==========================================
    // BUSCAR MOVIMIENTOS POR PRODUCTO
    // ==========================================

    @GetMapping("/producto/{productoId}")
    public ResponseEntity<List<MovimientoResponse>> buscarPorProducto(
            @PathVariable Long productoId) {

        return ResponseEntity.ok(
                movimientoService.buscarPorProducto(productoId));
    }

    // ==========================================
    // BUSCAR MOVIMIENTOS POR TIPO
    // ==========================================

    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<MovimientoResponse>> buscarPorTipo(
            @PathVariable TipoMovimiento tipo) {

        return ResponseEntity.ok(
                movimientoService.buscarPorTipo(tipo));
    }

    // ==========================================
    // REGISTRAR MOVIMIENTO
    // CON PROTECCIÓN IDEMPOTENTE
    // ==========================================

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    public ResponseEntity<MovimientoResponse> registrar(

            @Valid @RequestBody MovimientoRequest request,

            @RequestHeader("Idempotency-Key") String claveSolicitud,

            Authentication authentication) {

        MovimientoResponse response = movimientoService.registrar(
                request,
                authentication.getName(),
                claveSolicitud
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}