package com.dropmarketcol.config;

import com.dropmarketcol.usuarios.entity.Rol;
import com.dropmarketcol.usuarios.entity.Usuario;
import com.dropmarketcol.usuarios.repository.RolRepository;
import com.dropmarketcol.usuarios.repository.UsuarioRepository;
import com.dropmarketcol.enums.EstadoUsuario;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class AdminInitializer {

    @Bean
    public CommandLineRunner crearAdministradorInicial(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.initial-password}") String adminPassword) {

        return args -> {

            String correo = "sergioandrespinto@hotmail.com";


            if (usuarioRepository.existsByCorreo(correo)) {
                System.out.println("El administrador inicial ya existe.");
                return;
            }

            if (adminPassword == null || adminPassword.isBlank()) {
                throw new IllegalStateException(
                        "No se puede crear el administrador inicial: "
                                + "falta configurar ADMIN_INITIAL_PASSWORD."
                );
            }

            Rol rolAdmin = rolRepository.findByNombre("ADMIN")
                    .orElseThrow(() -> new IllegalStateException(
                            "No existe el rol ADMIN en la base de datos."
                    ));

            Usuario administrador = new Usuario();

            administrador.setNombre("Administrador");
            administrador.setCorreo(correo);
            administrador.setPassword(
                    passwordEncoder.encode(adminPassword)
            );
            administrador.setEstado(EstadoUsuario.ACTIVO);
            administrador.setRol(rolAdmin);
            administrador.setSede(null);

            usuarioRepository.save(administrador);

            System.out.println("Administrador inicial creado correctamente.");
        };
    }
}
