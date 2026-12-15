package com.dropmarketcol.auth.controller;

import com.dropmarketcol.auth.dto.LoginRequest;
import com.dropmarketcol.auth.dto.LoginResponse;
import com.dropmarketcol.auth.service.JwtService;
import com.dropmarketcol.enums.EstadoUsuario;
import com.dropmarketcol.usuarios.entity.Usuario;
import com.dropmarketcol.usuarios.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {

        Usuario usuario = usuarioRepository
                .findByCorreo(request.correo())
                .orElse(null);

        if (usuario == null ||
                !passwordEncoder.matches(
                        request.password(),
                        usuario.getPassword()
                )) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new LoginResponse(
                            null, null,
                            "Correo o contraseña incorrectos.",
                            null, null, null, null, null
                    ));
        }

        if (usuario.getEstado() == EstadoUsuario.PENDIENTE) {

            return respuestaBloqueada(
                    "Tu cuenta está pendiente de aprobación."
            );
        }

        if (usuario.getEstado() == EstadoUsuario.INACTIVO) {

            return respuestaBloqueada(
                    "Tu cuenta está inactiva. Contacta al administrador."
            );
        }

        if (usuario.getEstado() == EstadoUsuario.RECHAZADO) {

            return respuestaBloqueada(
                    "Tu solicitud de registro fue rechazada."
            );
        }

        String token = jwtService.generateToken(
                org.springframework.security.core.userdetails.User
                        .withUsername(usuario.getCorreo())
                        .password(usuario.getPassword())
                        .authorities(
                                "ROLE_" + usuario.getRol().getNombre()
                        )
                        .build()
        );

        return ResponseEntity.ok(
                new LoginResponse(
                        token,
                        "Bearer",
                        "Inicio de sesión exitoso.",
                        usuario.getId(),
                        usuario.getNombre(),
                        usuario.getCorreo(),
                        usuario.getRol().getNombre(),
                        usuario.getEstado().name()
                )
        );
    }

    private ResponseEntity<LoginResponse> respuestaBloqueada(
            String mensaje
    ) {

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(new LoginResponse(
                        null, null, mensaje,
                        null, null, null, null, null
                ));
    }
}