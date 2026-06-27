package com.hexagonal.spring.infrastructure.adapters.output.security;

import com.hexagonal.spring.application.ports.output.PasswordEncoderPort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Adaptador de infraestructura que implementa PasswordEncoderPort
 * usando BCrypt a través de Spring Security.
 */
@Component
public class PasswordEncoderAdapter implements PasswordEncoderPort {

    private final PasswordEncoder delegate;

    public PasswordEncoderAdapter() {
        this.delegate = new BCryptPasswordEncoder();
    }

    @Override
    public String codificar(String contrasena) {
        // Genera un hash BCrypt (incluye salt automáticamente)
        return delegate.encode(contrasena);
    }

    @Override
    public boolean coincidir(String contrasena, String contrasenaCodificada) {
        // Compara texto plano contra el hash BCrypt
        return delegate.matches(contrasena, contrasenaCodificada);
    }
}
