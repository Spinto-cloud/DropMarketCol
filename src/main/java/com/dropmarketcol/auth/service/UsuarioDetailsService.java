package com.dropmarketcol.auth.service;

import com.dropmarketcol.enums.EstadoUsuario;
import com.dropmarketcol.usuarios.entity.Usuario;
import com.dropmarketcol.usuarios.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String correo)
            throws UsernameNotFoundException {

        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No existe un usuario con ese correo."
                ));

        return User.withUsername(usuario.getCorreo())
                .password(usuario.getPassword())
                .authorities("ROLE_" + usuario.getRol().getNombre())
                .disabled(usuario.getEstado() != EstadoUsuario.ACTIVO)
                .build();
    }
}
