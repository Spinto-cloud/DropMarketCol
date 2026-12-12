package com.dropmarketcol.inventario.service;

import com.dropmarketcol.inventario.dto.InventarioResponse;
import com.dropmarketcol.inventario.dto.StockMinimoRequest;
import com.dropmarketcol.inventario.entity.Inventario;
import com.dropmarketcol.inventario.repository.InventarioRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InventarioService {

    private final InventarioRepository inventarioRepository;

    public InventarioService(
            InventarioRepository inventarioRepository) {
        this.inventarioRepository = inventarioRepository;
    }

    @Transactional(readOnly = true)
    public List<InventarioResponse> listar() {
        return inventarioRepository.findAll()
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public InventarioResponse buscarPorId(Long id) {
        return convertir(obtenerInventario(id));
    }

    @Transactional(readOnly = true)
    public List<InventarioResponse> buscarPorProducto(Long productoId) {
        return inventarioRepository.findByProductoId(productoId)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InventarioResponse> buscarPorBodega(Long bodegaId) {
        return inventarioRepository.findByBodegaId(bodegaId)
                .stream()
                .map(this::convertir)
                .toList();
    }

    public InventarioResponse actualizarStockMinimo(
            Long id, StockMinimoRequest request) {

        Inventario inventario = obtenerInventario(id);

        inventario.setStockMinimo(request.stockMinimo());

        return convertir(inventarioRepository.save(inventario));
    }

    private Inventario obtenerInventario(Long id) {
        return inventarioRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No existe el registro de inventario: " + id));
    }

    private InventarioResponse convertir(Inventario i) {

        int disponible = i.getStockActual() - i.getStockReservado();

        return new InventarioResponse(
                i.getId(),
                i.getProducto().getId(),
                i.getProducto().getNombre(),
                i.getProducto().getSku(),
                i.getBodega().getId(),
                i.getBodega().getNombre(),
                i.getStockActual(),
                i.getStockMinimo(),
                i.getStockReservado(),
                disponible
        );
    }
}