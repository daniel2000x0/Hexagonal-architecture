package com.hexagonal.spring.infrastructure.adapters.output.security;

import com.hexagonal.spring.application.ports.output.UsuarioRepositoryPort;
import com.hexagonal.spring.domain.model.Usuario;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

/**
 * Adaptador de infraestructura que implementa UserDetailsService de Spring Security.
 * Permite a Spring Security cargar usuarios desde nuestra fuente de datos (hexagonal).
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UsuarioRepositoryPort usuarioRepository;

    public UserDetailsServiceImpl(UsuarioRepositoryPort usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        // Busca el usuario a través del puerto hexagonal (no depende de JPA directamente)
        Usuario usuario = usuarioRepository.buscarPorCorreo(correo)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + correo));

        // Convierte los roles de dominio a GrantedAuthority de Spring Security
        var authorities = usuario.getRoles().stream()
                .map(rol -> new SimpleGrantedAuthority("ROLE_" + rol.getNombreRol()))
                .collect(Collectors.toSet());

        // Retorna un User de Spring Security con los datos del usuario
        return new User(usuario.getCorreo(), usuario.getContrasena(), authorities);
    }
}
