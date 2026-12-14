package com.dropmarketcol.pagos.controller;

import com.dropmarketcol.pagos.dto.PagoRequest;
import com.dropmarketcol.pagos.dto.PagoResponse;
import com.dropmarketcol.pagos.service.PagoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pagos")
@PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
public class PagoController {

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    // REGISTRAR PAGO
    @PostMapping
    public ResponseEntity<PagoResponse> registrar(
            @Valid @RequestBody PagoRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(pagoService.registrar(request));
    }

    // LISTAR TODOS LOS PAGOS
    @GetMapping
    public ResponseEntity<List<PagoResponse>> listarTodos() {
        return ResponseEntity.ok(pagoService.listarTodos());
    }

    // CONSULTAR PAGO POR ID
    @GetMapping("/{id}")
    public ResponseEntity<PagoResponse> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(pagoService.buscarPorId(id));
    }

    // CONSULTAR PAGOS POR PEDIDO
    @GetMapping("/pedido/{pedidoId}")
    public ResponseEntity<List<PagoResponse>> buscarPorPedido(
            @PathVariable Long pedidoId) {

        return ResponseEntity.ok(
                pagoService.buscarPorPedido(pedidoId));
    }

    // CONSULTAR PAGOS POR ESTADO
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<PagoResponse>> buscarPorEstado(
            @PathVariable String estado) {

        return ResponseEntity.ok(
                pagoService.buscarPorEstado(estado));
    }

    // ACTUALIZAR ESTADO DEL PAGO
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagoResponse> actualizarEstado(
            @PathVariable Long id,
            @RequestParam String estado) {

        return ResponseEntity.ok(
                pagoService.actualizarEstado(id, estado));
    }
}