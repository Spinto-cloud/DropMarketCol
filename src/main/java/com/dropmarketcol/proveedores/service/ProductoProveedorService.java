package com.dropmarketcol.proveedores.service;

import com.dropmarketcol.productos.entity.Producto;
import com.dropmarketcol.productos.repository.ProductoRepository;

import com.dropmarketcol.proveedores.dto.*;
import com.dropmarketcol.proveedores.entity.*;
import com.dropmarketcol.proveedores.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ProductoProveedorService {

    private final ProductoProveedorRepository repository;
    private final ProveedorRepository proveedorRepository;
    private final ProductoRepository productoRepository;
    private final HistorialStockProveedorRepository historialRepository;

    public ProductoProveedorService(
            ProductoProveedorRepository repository,
            ProveedorRepository proveedorRepository,
            ProductoRepository productoRepository,
            HistorialStockProveedorRepository historialRepository
    ) {
        this.repository = repository;
        this.proveedorRepository = proveedorRepository;
        this.productoRepository = productoRepository;
        this.historialRepository = historialRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoProveedorResponse> listar() {
        return repository.findByEstadoTrue()
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductoProveedorResponse buscarPorId(Long id) {
        return convertir(obtener(id));
    }

    @Transactional(readOnly = true)
    public List<ProductoProveedorResponse> listarPorProveedor(Long proveedorId) {
        return repository.findByProveedorId(proveedorId)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductoProveedorResponse> listarPorProducto(Long productoId) {
        return repository.findByProductoId(productoId)
                .stream()
                .map(this::convertir)
                .toList();
    }

    public ProductoProveedorResponse crear(ProductoProveedorRequest request) {

        if (repository.existsByProductoIdAndProveedorId(
                request.productoId(),
                request.proveedorId()
        )) {
            throw new IllegalArgumentException(
                    "Este producto ya está asociado a ese proveedor"
            );
        }

        Producto producto = productoRepository.findById(request.productoId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Producto no encontrado"
                ));

        Proveedor proveedor = proveedorRepository.findById(request.proveedorId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Proveedor no encontrado"
                ));

        if (!Boolean.TRUE.equals(producto.getEstado())) {
            throw new IllegalArgumentException("El producto está inactivo");
        }

        if (!Boolean.TRUE.equals(proveedor.getEstado())) {
            throw new IllegalArgumentException("El proveedor está inactivo");
        }

        ProductoProveedor relacion = new ProductoProveedor();

        relacion.setProducto(producto);
        relacion.setProveedor(proveedor);
        relacion.setSkuProveedor(request.skuProveedor());
        relacion.setCostoCompra(request.costoCompra());
        relacion.setStockInformado(request.stockInformado());
        relacion.setTiempoEntregaDias(request.tiempoEntregaDias());
        relacion.setEstado(request.estado() == null ? true : request.estado());

        ProductoProveedor guardado = repository.save(relacion);

        // Registrar el stock inicial en el historial.
        registrarHistorial(
                guardado,
                request.stockInformado(),
                "Registro inicial de disponibilidad del proveedor"
        );

        return convertir(guardado);
    }

    public ProductoProveedorResponse actualizar(
            Long id,
            ProductoProveedorRequest request
    ) {
        ProductoProveedor relacion = obtener(id);

        Producto producto = productoRepository.findById(request.productoId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Producto no encontrado"
                ));

        Proveedor proveedor = proveedorRepository.findById(request.proveedorId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Proveedor no encontrado"
                ));

        boolean duplicado = repository
                .existsByProductoIdAndProveedorId(
                        request.productoId(),
                        request.proveedorId()
                );

        if (duplicado &&
                (!relacion.getProducto().getId().equals(request.productoId())
                        || !relacion.getProveedor().getId().equals(request.proveedorId()))) {

            throw new IllegalArgumentException(
                    "Esta asociación producto-proveedor ya existe"
            );
        }

        relacion.setProducto(producto);
        relacion.setProveedor(proveedor);
        relacion.setSkuProveedor(request.skuProveedor());
        relacion.setCostoCompra(request.costoCompra());
        relacion.setTiempoEntregaDias(request.tiempoEntregaDias());
        relacion.setEstado(request.estado() == null ? true : request.estado());

        if (!relacion.getStockInformado().equals(request.stockInformado())) {
            actualizarStockInterno(
                    relacion,
                    request.stockInformado(),
                    "Actualización de stock desde edición de relación"
            );
        }

        return convertir(repository.save(relacion));
    }

    public void actualizarStock(Long id, ActualizarStockRequest request) {

        ProductoProveedor relacion = obtener(id);

        actualizarStockInterno(
                relacion,
                request.stockReportado(),
                request.observacion()
        );

        repository.save(relacion);
    }

    @Transactional(readOnly = true)
    public List<HistorialStockResponse> consultarHistorial(Long id) {

        obtener(id);

        return historialRepository
                .findByProductoProveedorIdOrderByFechaReporteDesc(id)
                .stream()
                .map(historial -> new HistorialStockResponse(
                        historial.getId(),
                        historial.getProductoProveedor().getId(),
                        historial.getStockReportado(),
                        historial.getFechaReporte(),
                        historial.getObservacion()
                ))
                .toList();
    }

    public void desactivar(Long id) {
        ProductoProveedor relacion = obtener(id);
        relacion.setEstado(false);
        repository.save(relacion);
    }

    private void actualizarStockInterno(
            ProductoProveedor relacion,
            Integer nuevoStock,
            String observacion
    ) {
        if (nuevoStock == null || nuevoStock < 0) {
            throw new IllegalArgumentException(
                    "El stock informado no puede ser negativo"
            );
        }

        relacion.setStockInformado(nuevoStock);
        relacion.setFechaActualizacionStock(LocalDateTime.now());

        registrarHistorial(relacion, nuevoStock, observacion);
    }

    private void registrarHistorial(
            ProductoProveedor relacion,
            Integer stock,
            String observacion
    ) {
        HistorialStockProveedor historial =
                new HistorialStockProveedor();

        historial.setProductoProveedor(relacion);
        historial.setStockReportado(stock);
        historial.setObservacion(observacion);

        historialRepository.save(historial);
    }

    private ProductoProveedor obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Relación producto-proveedor no encontrada: " + id
                ));
    }

    private ProductoProveedorResponse convertir(
            ProductoProveedor relacion
    ) {
        return new ProductoProveedorResponse(
                relacion.getId(),
                relacion.getProducto().getId(),
                relacion.getProducto().getNombre(),
                relacion.getProducto().getSku(),
                relacion.getProveedor().getId(),
                relacion.getProveedor().getRazonSocial(),
                relacion.getSkuProveedor(),
                relacion.getCostoCompra(),
                relacion.getStockInformado(),
                relacion.getFechaActualizacionStock(),
                relacion.getTiempoEntregaDias(),
                relacion.getEstado()
        );
    }
}