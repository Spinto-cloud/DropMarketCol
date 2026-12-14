package com.dropmarketcol.pedidos.controller;

import com.dropmarketcol.auditoria.service.AuditoriaService;
import com.dropmarketcol.pedidos.dto.ActualizarEstadoPedidoRequest;
import com.dropmarketcol.pedidos.dto.PedidoRequest;
import com.dropmarketcol.pedidos.dto.PedidoResponse;
import com.dropmarketcol.pedidos.entity.EstadoPedido;
import com.dropmarketcol.pedidos.service.PedidoService;
import com.dropmarketcol.usuarios.entity.Usuario;
import com.dropmarketcol.usuarios.repository.UsuarioRepository;

import jakarta.servlet.http.HttpServletRequest;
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
    private final AuditoriaService auditoriaService;
    private final UsuarioRepository usuarioRepository;

    public PedidoController(
            PedidoService pedidoService,
            AuditoriaService auditoriaService,
            UsuarioRepository usuarioRepository) {
        this.pedidoService = pedidoService;
        this.auditoriaService = auditoriaService;
        this.usuarioRepository = usuarioRepository;
    }

    // =====================================================
    // CREAR PEDIDO
    // =====================================================

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public ResponseEntity<PedidoResponse> crear(
            @Valid @RequestBody PedidoRequest request,
            Principal principal,
            HttpServletRequest httpRequest) {

        PedidoResponse respuesta =
                pedidoService.crear(request, principal.getName());

        registrarAuditoria(
                principal,
                "CREAR",
                "Pedido creado: " + respuesta.getNumeroPedido(),
                httpRequest
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    // =====================================================
    // LISTAR PEDIDOS
    // =====================================================

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public ResponseEntity<List<PedidoResponse>> listarTodos() {
        return ResponseEntity.ok(pedidoService.listarTodos());
    }

    // =====================================================
    // BUSCAR POR ID
    // =====================================================

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public ResponseEntity<PedidoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.buscarPorId(id));
    }

    // =====================================================
    // BUSCAR POR ESTADO
    // =====================================================

    @GetMapping("/estado/{estado}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public ResponseEntity<List<PedidoResponse>> buscarPorEstado(
            @PathVariable EstadoPedido estado) {

        return ResponseEntity.ok(pedidoService.buscarPorEstado(estado));
    }

    // =====================================================
    // BUSCAR POR CLIENTE
    // =====================================================

    @GetMapping("/cliente/{clienteId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public ResponseEntity<List<PedidoResponse>> buscarPorCliente(
            @PathVariable Long clienteId) {

        return ResponseEntity.ok(pedidoService.buscarPorCliente(clienteId));
    }

    // =====================================================
    // ACTUALIZAR ESTADO
    // =====================================================

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public ResponseEntity<PedidoResponse> actualizarEstado(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarEstadoPedidoRequest request,
            Principal principal,
            HttpServletRequest httpRequest) {

        PedidoResponse respuesta =
                pedidoService.actualizarEstado(id, request.getEstado());

        String accion = switch (respuesta.getEstado()) {
            case CONFIRMADO -> "CONFIRMAR";
            case CANCELADO -> "CANCELAR";
            case EN_PROCESO -> "INICIAR_PROCESO";
            case ENTREGADO -> "ENTREGAR";
            default -> "ACTUALIZAR_ESTADO";
        };

        registrarAuditoria(
                principal,
                accion,
                "Pedido " + respuesta.getNumeroPedido()
                        + " actualizado al estado "
                        + respuesta.getEstado(),
                httpRequest
        );

        return ResponseEntity.ok(respuesta);
    }

    // =====================================================
    // CONFIRMAR ABASTECIMIENTO DEL PROVEEDOR
    // =====================================================

    @PatchMapping("/abastecimientos/{abastecimientoId}/confirmar")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public ResponseEntity<Void> confirmarAbastecimientoProveedor(
            @PathVariable Long abastecimientoId,
            Principal principal,
            HttpServletRequest httpRequest) {

        pedidoService.confirmarAbastecimientoProveedor(abastecimientoId);

        registrarAuditoria(
                principal,
                "CONFIRMAR_ABASTECIMIENTO",
                "Abastecimiento de proveedor confirmado. ID: "
                        + abastecimientoId,
                httpRequest
        );

        return ResponseEntity.noContent().build();
    }

    // =====================================================
    // DESPACHAR PEDIDO
    // =====================================================

    @PatchMapping("/{id}/despachar")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public ResponseEntity<PedidoResponse> despachar(
            @PathVariable Long id,
            Principal principal,
            HttpServletRequest httpRequest) {

        PedidoResponse respuesta = pedidoService.despacharPedido(id);

        registrarAuditoria(
                principal,
                "DESPACHAR",
                "Pedido " + respuesta.getNumeroPedido() + " despachado",
                httpRequest
        );

        return ResponseEntity.ok(respuesta);
    }

    // =====================================================
    // REGISTRAR AUDITORÍA
    // =====================================================

    private void registrarAuditoria(
            Principal principal,
            String accion,
            String descripcion,
            HttpServletRequest httpRequest) {

        Usuario usuario = usuarioRepository.findByCorreo(principal.getName())
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se encontró el usuario para auditoría"));

        auditoriaService.registrar(
                usuario.getId(),
                "PEDIDOS",
                accion,
                descripcion,
                httpRequest.getRemoteAddr()
        );
    }
}