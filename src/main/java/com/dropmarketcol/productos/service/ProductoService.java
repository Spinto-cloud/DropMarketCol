package com.dropmarketcol.productos.service;

import com.dropmarketcol.categorias.entity.CategoriaProducto;
import com.dropmarketcol.categorias.repository.CategoriaProductoRepository;
import com.dropmarketcol.productos.dto.ProductoRequest;
import com.dropmarketcol.productos.dto.ProductoResponse;
import com.dropmarketcol.productos.entity.Producto;
import com.dropmarketcol.productos.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaProductoRepository categoriaRepository;

    public ProductoService(
            ProductoRepository productoRepository,
            CategoriaProductoRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listarProductos() {
        return productoRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtenerProducto(Long id) {
        Producto producto = buscarProducto(id);
        return convertirRespuesta(producto);
    }

    public ProductoResponse crearProducto(ProductoRequest request) {

        if (productoRepository.existsBySkuIgnoreCase(request.getSku())) {
            throw new IllegalArgumentException(
                    "Ya existe un producto con ese SKU");
        }

        CategoriaProducto categoria = buscarCategoria(request.getCategoriaId());

        Producto producto = new Producto();
        asignarDatos(producto, request, categoria);

        Producto guardado = productoRepository.save(producto);

        return convertirRespuesta(guardado);
    }

    public ProductoResponse actualizarProducto(
            Long id, ProductoRequest request) {

        Producto producto = buscarProducto(id);

        boolean skuExiste = productoRepository.existsBySkuIgnoreCase(
                request.getSku());

        if (skuExiste && !producto.getSku().equalsIgnoreCase(request.getSku())) {
            throw new IllegalArgumentException(
                    "Ya existe otro producto con ese SKU");
        }

        CategoriaProducto categoria = buscarCategoria(request.getCategoriaId());

        asignarDatos(producto, request, categoria);

        Producto actualizado = productoRepository.save(producto);

        return convertirRespuesta(actualizado);
    }

    public void eliminarProducto(Long id) {
        Producto producto = buscarProducto(id);
        productoRepository.delete(producto);
    }

    private Producto buscarProducto(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe un producto con el ID: " + id));
    }

    private CategoriaProducto buscarCategoria(Long categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe una categoría con el ID: " + categoriaId));
    }

    private void asignarDatos(
            Producto producto,
            ProductoRequest request,
            CategoriaProducto categoria) {

        producto.setNombre(request.getNombre());
        producto.setDescripcion(request.getDescripcion());
        producto.setSku(request.getSku());
        producto.setCategoria(categoria);
        producto.setPrecioVenta(request.getPrecioVenta());
        producto.setModalidad(request.getModalidad());
        producto.setEstado(
                request.getEstado() != null ? request.getEstado() : true);
    }

    private ProductoResponse convertirRespuesta(Producto producto) {

        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getSku(),
                producto.getCategoria().getId(),
                producto.getCategoria().getNombre(),
                producto.getPrecioVenta(),
                producto.getModalidad(),
                producto.getEstado(),
                producto.getFechaCreacion()
        );
    }
}