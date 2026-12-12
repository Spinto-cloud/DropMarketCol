package com.dropmarketcol.inventario.controller;

import com.dropmarketcol.inventario.dto.InventarioResponse;
import com.dropmarketcol.inventario.dto.StockMinimoRequest;
import com.dropmarketcol.inventario.service.InventarioService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventario")
public class InventarioController {

    private final InventarioService inventarioService;

    public InventarioController(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
    }

    @GetMapping
    public ResponseEntity<List<InventarioResponse>> listar() {
        return ResponseEntity.ok(inventarioService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<InventarioResponse> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(inventarioService.buscarPorId(id));
    }

    @GetMapping("/producto/{productoId}")
    public ResponseEntity<List<InventarioResponse>> buscarPorProducto(
            @PathVariable Long productoId) {

        return ResponseEntity.ok(
                inventarioService.buscarPorProducto(productoId));
    }

    @GetMapping("/bodega/{bodegaId}")
    public ResponseEntity<List<InventarioResponse>> buscarPorBodega(
            @PathVariable Long bodegaId) {

        return ResponseEntity.ok(
                inventarioService.buscarPorBodega(bodegaId));
    }

    @PutMapping("/{id}/stock-minimo")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InventarioResponse> actualizarStockMinimo(
            @PathVariable Long id,
            @Valid @RequestBody StockMinimoRequest request) {

        return ResponseEntity.ok(
                inventarioService.actualizarStockMinimo(id, request));
    }
}