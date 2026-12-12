package com.dropmarketcol.bodegas.controller;

import com.dropmarketcol.bodegas.dto.BodegaRequest;
import com.dropmarketcol.bodegas.dto.BodegaResponse;
import com.dropmarketcol.bodegas.service.BodegaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bodegas")
public class BodegaController {

    private final BodegaService bodegaService;

    public BodegaController(BodegaService bodegaService) {
        this.bodegaService = bodegaService;
    }

    @GetMapping
    public List<BodegaResponse> listar() {
        return bodegaService.listar();
    }

    @GetMapping("/{id}")
    public BodegaResponse buscarPorId(@PathVariable Long id) {
        return bodegaService.buscarPorId(id);
    }

    @GetMapping("/sede/{sedeId}")
    public List<BodegaResponse> listarPorSede(
            @PathVariable Long sedeId) {
        return bodegaService.listarPorSede(sedeId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public BodegaResponse crear(
            @Valid @RequestBody BodegaRequest request) {
        return bodegaService.crear(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public BodegaResponse actualizar(
            @PathVariable Long id,
            @Valid @RequestBody BodegaRequest request) {
        return bodegaService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void desactivar(@PathVariable Long id) {
        bodegaService.desactivar(id);
    }
}