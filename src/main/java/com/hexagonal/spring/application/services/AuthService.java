package com.hexagonal.spring.application.services;

import com.hexagonal.spring.application.ports.input.AutenticarUsuarioUseCase;
import com.hexagonal.spring.application.ports.input.RegistrarUsuarioUseCase;
import com.hexagonal.spring.application.ports.output.PasswordEncoderPort;
import com.hexagonal.spring.application.ports.output.TokenPort;
import com.hexagonal.spring.application.ports.output.UsuarioRepositoryPort;
import com.hexagonal.spring.domain.exception.CredencialesInvalidasException;
import com.hexagonal.spring.domain.model.Usuario;

/** Servicio de aplicación que implementa los casos de uso de autenticación y registro. */
public class AuthService implements AutenticarUsuarioUseCase, RegistrarUsuarioUseCase {

    private final UsuarioRepositoryPort usuarioRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenPort tokenPort;

    public AuthService(UsuarioRepositoryPort usuarioRepository,
                       PasswordEncoderPort passwordEncoder,
                       TokenPort tokenPort) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenPort = tokenPort;
    }

    @Override
    public String autenticar(String correo, String contrasena) {
        // 1. Buscar usuario por correo
        Usuario usuario = usuarioRepository.buscarPorCorreo(correo)
                .orElseThrow(() -> new CredencialesInvalidasException("Credenciales inválidas"));

        // 2. Verificar que la contraseña coincida con el hash almacenado
        if (!passwordEncoder.coincidir(contrasena, usuario.getContrasena())) {
            throw new CredencialesInvalidasException("Credenciales inválidas");
        }

        // 3. Generar y devolver un JWT
        return tokenPort.generarToken(usuario);
    }

    @Override
    public Usuario registrar(Usuario usuario) {
        // Codificar la contraseña antes de persistir
        usuario.setContrasena(passwordEncoder.codificar(usuario.getContrasena()));
        return usuarioRepository.guardar(usuario);
    }
}
