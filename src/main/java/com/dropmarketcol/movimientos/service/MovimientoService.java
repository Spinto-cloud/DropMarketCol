package com.dropmarketcol.movimientos.service;

import com.dropmarketcol.movimientos.entity.Movimiento;
import com.dropmarketcol.movimientos.dto.MovimientoRequest;
import com.dropmarketcol.movimientos.dto.MovimientoResponse;
import com.dropmarketcol.movimientos.repository.MovimientoRepository;

import com.dropmarketcol.inventario.entity.Inventario;
import com.dropmarketcol.inventario.repository.InventarioRepository;

import com.dropmarketcol.productos.entity.Producto;
import com.dropmarketcol.productos.repository.ProductoRepository;

import com.dropmarketcol.bodegas.entity.Bodega;
import com.dropmarketcol.bodegas.repository.BodegaRepository;

import com.dropmarketcol.usuarios.entity.Usuario;
import com.dropmarketcol.usuarios.repository.UsuarioRepository;

import com.dropmarketcol.enums.TipoMovimiento;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final InventarioRepository inventarioRepository;
    private final ProductoRepository productoRepository;
    private final BodegaRepository bodegaRepository;
    private final UsuarioRepository usuarioRepository;

    public MovimientoService(
            MovimientoRepository movimientoRepository,
            InventarioRepository inventarioRepository,
            ProductoRepository productoRepository,
            BodegaRepository bodegaRepository,
            UsuarioRepository usuarioRepository) {

        this.movimientoRepository = movimientoRepository;
        this.inventarioRepository = inventarioRepository;
        this.productoRepository = productoRepository;
        this.bodegaRepository = bodegaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // ==========================================
    // LISTAR MOVIMIENTOS
    // ==========================================

    @Transactional(readOnly = true)
    public List<MovimientoResponse> listar() {

        return movimientoRepository.findAllByOrderByFechaDesc()
                .stream()
                .map(this::convertir)
                .toList();
    }

    // ==========================================
    // BUSCAR MOVIMIENTO POR ID
    // ==========================================

    @Transactional(readOnly = true)
    public MovimientoResponse buscarPorId(Long id) {

        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Movimiento no encontrado: " + id));

        return convertir(movimiento);
    }

    // ==========================================
    // BUSCAR MOVIMIENTOS POR PRODUCTO
    // ==========================================

    @Transactional(readOnly = true)
    public List<MovimientoResponse> buscarPorProducto(Long productoId) {

        return movimientoRepository.findByProductoId(productoId)
                .stream()
                .map(this::convertir)
                .toList();
    }

    // ==========================================
    // BUSCAR MOVIMIENTOS POR TIPO
    // ==========================================

    @Transactional(readOnly = true)
    public List<MovimientoResponse> buscarPorTipo(TipoMovimiento tipo) {

        return movimientoRepository.findByTipo(tipo)
                .stream()
                .map(this::convertir)
                .toList();
    }

    // ==========================================
    // REGISTRAR MOVIMIENTO CON IDEMPOTENCIA
    // ==========================================

    public MovimientoResponse registrar(
            MovimientoRequest request,
            String correoUsuario,
            String claveSolicitud) {

        // Validar clave de solicitud
        if (claveSolicitud == null || claveSolicitud.isBlank()) {
            throw new IllegalArgumentException(
                    "La clave Idempotency-Key es obligatoria");
        }

        if (claveSolicitud.length() > 100) {
            throw new IllegalArgumentException(
                    "La clave Idempotency-Key no puede superar 100 caracteres");
        }

        // Comprobar si la solicitud ya fue procesada
        var movimientoExistente = movimientoRepository
                .findByClaveSolicitud(claveSolicitud);

        if (movimientoExistente.isPresent()) {
            // Devolver el movimiento anterior sin modificar inventario
            return convertir(movimientoExistente.get());
        }

        // Validar las bodegas según el tipo de movimiento
        validarBodegas(request);

        // Buscar producto
        Producto producto = productoRepository.findById(
                        request.productoId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Producto no encontrado"));

        if (!Boolean.TRUE.equals(producto.getEstado())) {
            throw new IllegalArgumentException(
                    "El producto está inactivo");
        }

        // Buscar usuario autenticado
        Usuario usuario = usuarioRepository.findByCorreo(correoUsuario)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuario autenticado no encontrado"));

        Bodega origen = null;
        Bodega destino = null;

        // Obtener bodega de origen si corresponde
        if (request.bodegaOrigenId() != null) {
            origen = obtenerBodega(request.bodegaOrigenId());
        }

        // Obtener bodega de destino si corresponde
        if (request.bodegaDestinoId() != null) {
            destino = obtenerBodega(request.bodegaDestinoId());
        }

        // ==========================================
        // PROCESAR SEGÚN EL TIPO DE MOVIMIENTO
        // ==========================================

        switch (request.tipo()) {

            // --------------------------------------
            // ENTRADA
            // --------------------------------------

            case ENTRADA -> {

                Inventario inventario = obtenerOCrearInventario(
                        producto, destino);

                inventario.setStockActual(
                        inventario.getStockActual() + request.cantidad());

                inventarioRepository.save(inventario);
            }

            // --------------------------------------
            // SALIDA
            // --------------------------------------

            case SALIDA -> {

                Inventario inventario = obtenerInventarioBloqueado(
                        producto.getId(), origen.getId());

                validarStockDisponible(inventario, request.cantidad());

                inventario.setStockActual(
                        inventario.getStockActual() - request.cantidad());

                inventarioRepository.save(inventario);
            }

            // --------------------------------------
            // TRASLADO
            // --------------------------------------

            case TRASLADO -> {

                Inventario inventarioOrigen =
                        obtenerInventarioBloqueado(
                                producto.getId(), origen.getId());

                validarStockDisponible(
                        inventarioOrigen, request.cantidad());

                Inventario inventarioDestino =
                        obtenerOCrearInventario(producto, destino);

                inventarioOrigen.setStockActual(
                        inventarioOrigen.getStockActual()
                                - request.cantidad());

                inventarioDestino.setStockActual(
                        inventarioDestino.getStockActual()
                                + request.cantidad());

                inventarioRepository.save(inventarioOrigen);
                inventarioRepository.save(inventarioDestino);
            }
        }

        // ==========================================
        // GUARDAR MOVIMIENTO
        // ==========================================

        Movimiento movimiento = new Movimiento();

        movimiento.setProducto(producto);
        movimiento.setBodegaOrigen(origen);
        movimiento.setBodegaDestino(destino);
        movimiento.setUsuario(usuario);
        movimiento.setTipo(request.tipo());
        movimiento.setCantidad(request.cantidad());
        movimiento.setObservacion(request.observacion());

        // Guardar clave única para evitar duplicados
        movimiento.setClaveSolicitud(claveSolicitud);

        return convertir(movimientoRepository.save(movimiento));
    }

    // ==========================================
    // VALIDAR BODEGAS
    // ==========================================

    private void validarBodegas(MovimientoRequest request) {

        if (request.tipo() == TipoMovimiento.ENTRADA) {

            if (request.bodegaOrigenId() != null
                    || request.bodegaDestinoId() == null) {

                throw new IllegalArgumentException(
                        "Una entrada requiere únicamente bodega destino");
            }
        }

        if (request.tipo() == TipoMovimiento.SALIDA) {

            if (request.bodegaOrigenId() == null
                    || request.bodegaDestinoId() != null) {

                throw new IllegalArgumentException(
                        "Una salida requiere únicamente bodega origen");
            }
        }

        if (request.tipo() == TipoMovimiento.TRASLADO) {

            if (request.bodegaOrigenId() == null
                    || request.bodegaDestinoId() == null
                    || request.bodegaOrigenId().equals(
                    request.bodegaDestinoId())) {

                throw new IllegalArgumentException(
                        "El traslado requiere dos bodegas diferentes");
            }
        }
    }

    // ==========================================
    // OBTENER BODEGA
    // ==========================================

    private Bodega obtenerBodega(Long id) {

        Bodega bodega = bodegaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Bodega no encontrada: " + id));

        if (!Boolean.TRUE.equals(bodega.getEstado())) {
            throw new IllegalArgumentException(
                    "La bodega está inactiva");
        }

        return bodega;
    }

    // ==========================================
    // OBTENER INVENTARIO CON BLOQUEO
    // ==========================================

    private Inventario obtenerInventarioBloqueado(
            Long productoId, Long bodegaId) {

        return inventarioRepository.buscarParaActualizar(
                        productoId, bodegaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe inventario para este producto y bodega"));
    }

    // ==========================================
    // OBTENER O CREAR INVENTARIO
    // ==========================================

    private Inventario obtenerOCrearInventario(
            Producto producto, Bodega bodega) {

        return inventarioRepository
                .buscarParaActualizar(producto.getId(), bodega.getId())
                .orElseGet(() -> {

                    Inventario nuevo = new Inventario();

                    nuevo.setProducto(producto);
                    nuevo.setBodega(bodega);
                    nuevo.setStockActual(0);
                    nuevo.setStockMinimo(0);
                    nuevo.setStockReservado(0);

                    return inventarioRepository.saveAndFlush(nuevo);
                });
    }

    // ==========================================
    // VALIDAR STOCK DISPONIBLE
    // ==========================================

    private void validarStockDisponible(
            Inventario inventario, Integer cantidad) {

        int disponible = inventario.getStockActual()
                - inventario.getStockReservado();

        if (disponible < cantidad) {
            throw new IllegalArgumentException(
                    "Stock insuficiente. Disponible: " + disponible);
        }
    }

    // ==========================================
    // CONVERTIR ENTIDAD A DTO
    // ==========================================

    private MovimientoResponse convertir(Movimiento m) {

        return new MovimientoResponse(
                m.getId(),
                m.getProducto().getId(),
                m.getProducto().getNombre(),
                m.getProducto().getSku(),
                m.getBodegaOrigen() != null
                        ? m.getBodegaOrigen().getId() : null,
                m.getBodegaOrigen() != null
                        ? m.getBodegaOrigen().getNombre() : null,
                m.getBodegaDestino() != null
                        ? m.getBodegaDestino().getId() : null,
                m.getBodegaDestino() != null
                        ? m.getBodegaDestino().getNombre() : null,
                m.getUsuario().getId(),
                m.getUsuario().getNombre(),
                m.getTipo(),
                m.getCantidad(),
                m.getObservacion(),
                m.getFecha()
        );
    }
}