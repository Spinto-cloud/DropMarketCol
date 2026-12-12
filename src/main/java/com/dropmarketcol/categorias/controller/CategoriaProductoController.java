package com.dropmarketcol.categorias.controller;

import com.dropmarketcol.categorias.dto.CategoriaProductoRequest;
import com.dropmarketcol.categorias.dto.CategoriaProductoResponse;
import com.dropmarketcol.categorias.service.CategoriaProductoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaProductoController {

    private final CategoriaProductoService categoriaService;

    public CategoriaProductoController(
            CategoriaProductoService categoriaService) {
        this.categoriaService = categoriaService;
    }

    // Consultar todas las categorías: ADMIN y EMPLEADO
    @GetMapping
    public List<CategoriaProductoResponse> listarCategorias() {
        return categoriaService.listarCategorias();
    }

    // Consultar categoría por ID: ADMIN y EMPLEADO
    @GetMapping("/{id}")
    public CategoriaProductoResponse buscarPorId(@PathVariable Long id) {
        return categoriaService.buscarPorId(id);
    }

    // Crear categoría: solo ADMIN
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CategoriaProductoResponse crearCategoria(
            @Valid @RequestBody CategoriaProductoRequest request) {
        return categoriaService.crearCategoria(request);
    }

    // Actualizar categoría: solo ADMIN
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CategoriaProductoResponse actualizarCategoria(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaProductoRequest request) {
        return categoriaService.actualizarCategoria(id, request);
    }

    // Eliminar categoría: solo ADMIN
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminarCategoria(@PathVariable Long id) {
        categoriaService.eliminarCategoria(id);
    }
}
