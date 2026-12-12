package com.dropmarketcol.categorias.service;

import com.dropmarketcol.categorias.dto.CategoriaProductoRequest;
import com.dropmarketcol.categorias.dto.CategoriaProductoResponse;
import com.dropmarketcol.categorias.entity.CategoriaProducto;
import com.dropmarketcol.categorias.repository.CategoriaProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoriaProductoService {

    private final CategoriaProductoRepository categoriaRepository;

    public CategoriaProductoService(
            CategoriaProductoRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    // Consultar todas las categorías
    @Transactional(readOnly = true)
    public List<CategoriaProductoResponse> listarCategorias() {

        return categoriaRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // Consultar categoría por ID
    @Transactional(readOnly = true)
    public CategoriaProductoResponse buscarPorId(Long id) {

        CategoriaProducto categoria = categoriaRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No existe una categoría con el ID: " + id
                        )
                );

        return convertirRespuesta(categoria);
    }

    // Registrar categoría
    public CategoriaProductoResponse crearCategoria(
            CategoriaProductoRequest request) {

        if (categoriaRepository.existsByNombreIgnoreCase(request.getNombre())) {
            throw new IllegalArgumentException(
                    "Ya existe una categoría con ese nombre."
            );
        }

        CategoriaProducto categoria = new CategoriaProducto();

        categoria.setNombre(request.getNombre().trim());
        categoria.setDescripcion(request.getDescripcion());
        categoria.setEstado(
                request.getEstado() == null ? true : request.getEstado()
        );

        CategoriaProducto guardada = categoriaRepository.save(categoria);

        return convertirRespuesta(guardada);
    }

    // Actualizar categoría
    public CategoriaProductoResponse actualizarCategoria(
            Long id,
            CategoriaProductoRequest request) {

        CategoriaProducto categoria = categoriaRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No existe una categoría con el ID: " + id
                        )
                );

        if (!categoria.getNombre().equalsIgnoreCase(request.getNombre().trim())
                && categoriaRepository.existsByNombreIgnoreCase(request.getNombre())) {

            throw new IllegalArgumentException(
                    "Ya existe otra categoría con ese nombre."
            );
        }

        categoria.setNombre(request.getNombre().trim());
        categoria.setDescripcion(request.getDescripcion());

        if (request.getEstado() != null) {
            categoria.setEstado(request.getEstado());
        }

        return convertirRespuesta(categoriaRepository.save(categoria));
    }

    // Eliminar categoría
    public void eliminarCategoria(Long id) {

        CategoriaProducto categoria = categoriaRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No existe una categoría con el ID: " + id
                        )
                );

        categoriaRepository.delete(categoria);
    }

    // Convertir entidad a DTO de respuesta
    private CategoriaProductoResponse convertirRespuesta(
            CategoriaProducto categoria) {

        return new CategoriaProductoResponse(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getDescripcion(),
                categoria.getEstado()
        );
    }
}
