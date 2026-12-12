
package com.dropmarketcol.usuarios.controller;

import com.dropmarketcol.usuarios.dto.UsuarioRequest;
import com.dropmarketcol.usuarios.dto.UsuarioResponse;
import com.dropmarketcol.usuarios.dto.AprobacionUsuarioRequest;
import com.dropmarketcol.usuarios.entity.Usuario;
import com.dropmarketcol.usuarios.repository.UsuarioRepository;
import com.dropmarketcol.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;

    public UsuarioController(
            UsuarioService usuarioService,
            UsuarioRepository usuarioRepository) {
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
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

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listarUsuarios() {

        List<UsuarioResponse> usuarios = usuarioService.listarUsuarios()
                .stream()
                .map(this::convertirRespuesta)
                .toList();

        return ResponseEntity.ok(usuarios);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/pendientes")
    public ResponseEntity<List<UsuarioResponse>> listarUsuariosPendientes() {

        List<UsuarioResponse> usuarios = usuarioService
                .listarUsuariosPendientes()
                .stream()
                .map(this::convertirRespuesta)
                .toList();

        return ResponseEntity.ok(usuarios);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscarPorId(
            @PathVariable Long id) {

        return usuarioService.buscarPorId(id)
                .map(this::convertirRespuesta)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Aprobar o rechazar un usuario pendiente
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/aprobacion")
    public ResponseEntity<UsuarioResponse> aprobarORechazarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody AprobacionUsuarioRequest request,
            Authentication authentication) {

        Usuario administrador = usuarioRepository
                .findByCorreo(authentication.getName())
                .orElseThrow(() -> new IllegalStateException(
                        "No se encontró el administrador autenticado."
                ));

        Usuario usuarioActualizado =
                usuarioService.aprobarORechazarUsuario(
                        id,
                        request.getAprobado(),
                        administrador
                );

        return ResponseEntity.ok(
                convertirRespuesta(usuarioActualizado)
        );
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
