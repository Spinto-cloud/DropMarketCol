package com.dropmarketcol.proveedores.controller;

import com.dropmarketcol.proveedores.dto.*;
import com.dropmarketcol.proveedores.service.ProductoProveedorService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos-proveedores")
public class ProductoProveedorController {

    private final ProductoProveedorService service;

    public ProductoProveedorController(ProductoProveedorService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProductoProveedorResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public ProductoProveedorResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping("/proveedor/{proveedorId}")
    public List<ProductoProveedorResponse> listarPorProveedor(
            @PathVariable Long proveedorId
    ) {
        return service.listarPorProveedor(proveedorId);
    }

    @GetMapping("/producto/{productoId}")
    public List<ProductoProveedorResponse> listarPorProducto(
            @PathVariable Long productoId
    ) {
        return service.listarPorProducto(productoId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ProductoProveedorResponse crear(
            @Valid @RequestBody ProductoProveedorRequest request
    ) {
        return service.crear(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductoProveedorResponse actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProductoProveedorRequest request
    ) {
        return service.actualizar(id, request);
    }

    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    public void actualizarStock(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarStockRequest request
    ) {
        service.actualizarStock(id, request);
    }

    @GetMapping("/{id}/historial")
    public List<HistorialStockResponse> consultarHistorial(
            @PathVariable Long id
    ) {
        return service.consultarHistorial(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void desactivar(@PathVariable Long id) {
        service.desactivar(id);
    }
}