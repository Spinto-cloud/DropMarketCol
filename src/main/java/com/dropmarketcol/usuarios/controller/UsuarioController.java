package com.dropmarketcol.usuarios.controller;

import com.dropmarketcol.usuarios.dto.UsuarioRequest;
import com.dropmarketcol.usuarios.dto.UsuarioResponse;
import com.dropmarketcol.usuarios.entity.Usuario;
import com.dropmarketcol.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrarUsuario(
            @Valid @RequestBody UsuarioRequest request) {

        Usuario usuario = usuarioService.registrarUsuario(
                request.getNombre(),
                request.getCorreo(),
                request.getPassword(),
                request.getSedeId()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertirRespuesta(usuario));
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listarUsuarios() {
        List<UsuarioResponse> usuarios = usuarioService.listarUsuarios()
                .stream()
                .map(this::convertirRespuesta)
                .toList();

        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/pendientes")
    public ResponseEntity<List<UsuarioResponse>> listarUsuariosPendientes() {

        List<UsuarioResponse> usuarios = usuarioService
                .listarUsuariosPendientes()
                .stream()
                .map(this::convertirRespuesta)
                .toList();

        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscarPorId(
            @PathVariable Long id) {

        return usuarioService.buscarPorId(id)
                .map(this::convertirRespuesta)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    private UsuarioResponse convertirRespuesta(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getEstado(),
                usuario.getRol().getNombre(),
                usuario.getSede() != null
                        ? usuario.getSede().getNombre()
                        : null
        );
    }
}
