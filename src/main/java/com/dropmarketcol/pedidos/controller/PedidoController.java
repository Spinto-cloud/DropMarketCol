package com.dropmarketcol.pedidos.controller;

import com.dropmarketcol.pedidos.dto.ActualizarEstadoPedidoRequest;
import com.dropmarketcol.pedidos.dto.PedidoRequest;
import com.dropmarketcol.pedidos.dto.PedidoResponse;
import com.dropmarketcol.pedidos.entity.EstadoPedido;
import com.dropmarketcol.pedidos.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public ResponseEntity<PedidoResponse> crear(
            @Valid @RequestBody PedidoRequest request,
            Principal principal) {

        PedidoResponse respuesta = pedidoService.crear(request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public ResponseEntity<List<PedidoResponse>> listarTodos() {
        return ResponseEntity.ok(pedidoService.listarTodos());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public ResponseEntity<PedidoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.buscarPorId(id));
    }

    @GetMapping("/estado/{estado}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public ResponseEntity<List<PedidoResponse>> buscarPorEstado(
            @PathVariable EstadoPedido estado) {
        return ResponseEntity.ok(pedidoService.buscarPorEstado(estado));
    }

    @GetMapping("/cliente/{clienteId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public ResponseEntity<List<PedidoResponse>> buscarPorCliente(
            @PathVariable Long clienteId) {
        return ResponseEntity.ok(pedidoService.buscarPorCliente(clienteId));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public ResponseEntity<PedidoResponse> actualizarEstado(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarEstadoPedidoRequest request) {
        return ResponseEntity.ok(
                pedidoService.actualizarEstado(id, request.getEstado())
        );
    }

    @PatchMapping("/abastecimientos/{abastecimientoId}/confirmar")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public ResponseEntity<Void> confirmarAbastecimientoProveedor(
            @PathVariable Long abastecimientoId) {
        pedidoService.confirmarAbastecimientoProveedor(abastecimientoId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/despachar")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public ResponseEntity<PedidoResponse> despachar(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.despacharPedido(id));
    }
}