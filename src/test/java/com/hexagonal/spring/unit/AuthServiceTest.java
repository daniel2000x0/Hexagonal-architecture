package com.hexagonal.spring.unit;

import com.hexagonal.spring.application.ports.output.PasswordEncoderPort;
import com.hexagonal.spring.application.ports.output.TokenPort;
import com.hexagonal.spring.application.ports.output.UsuarioRepositoryPort;
import com.hexagonal.spring.application.services.AuthService;
import com.hexagonal.spring.domain.exception.CorreoDuplicadoException;
import com.hexagonal.spring.domain.exception.CredencialesInvalidasException;
import com.hexagonal.spring.domain.model.Rol;
import com.hexagonal.spring.domain.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UsuarioRepositoryPort usuarioRepository;
    @Mock private PasswordEncoderPort passwordEncoder;
    @Mock private TokenPort tokenPort;

    private AuthService authService;
    private Usuario usuarioValido;

    @BeforeEach
    void setUp() {
        authService = new AuthService(usuarioRepository, passwordEncoder, tokenPort);
        usuarioValido = new Usuario(1L, "Test", "test@test.com", "pass123", true, null,
                Set.of(new Rol(1L, "USER", "Usuario", null)));
    }

    @Test
    @DisplayName("autenticar con credenciales válidas → devuelve token")
    void autenticarExitoso() {
        when(usuarioRepository.buscarPorCorreo("test@test.com")).thenReturn(Optional.of(usuarioValido));
        when(passwordEncoder.coincidir("pass123", "pass123")).thenReturn(true);
        when(tokenPort.generarToken(usuarioValido)).thenReturn("jwt-token");

        String token = authService.autenticar("test@test.com", "pass123");

        assertEquals("jwt-token", token);
        verify(usuarioRepository).buscarPorCorreo("test@test.com");
        verify(passwordEncoder).coincidir("pass123", "pass123");
        verify(tokenPort).generarToken(usuarioValido);
    }

    @Test
    @DisplayName("autenticar con correo inexistente → lanza CredencialesInvalidasException")
    void autenticarCorreoInexistente() {
        when(usuarioRepository.buscarPorCorreo("noexiste@test.com")).thenReturn(Optional.empty());

        assertThrows(CredencialesInvalidasException.class,
                () -> authService.autenticar("noexiste@test.com", "pass"));
    }

    @Test
    @DisplayName("autenticar con contraseña incorrecta → lanza CredencialesInvalidasException")
    void autenticarContrasenaIncorrecta() {
        when(usuarioRepository.buscarPorCorreo("test@test.com")).thenReturn(Optional.of(usuarioValido));
        when(passwordEncoder.coincidir("wrong", "pass123")).thenReturn(false);

        assertThrows(CredencialesInvalidasException.class,
                () -> authService.autenticar("test@test.com", "wrong"));
    }

    @Test
    @DisplayName("registrar usuario nuevo → codifica contraseña, guarda y devuelve usuario")
    void registrarExitoso() {
        Usuario nuevo = new Usuario(null, "Nuevo", "nuevo@test.com", "rawpass", true, null,
                Set.of(new Rol(null, "USER", null, null)));
        Usuario guardado = new Usuario(2L, "Nuevo", "nuevo@test.com", "encoded", true, null,
                Set.of(new Rol(1L, "USER", null, null)));

        when(passwordEncoder.codificar("rawpass")).thenReturn("encoded");
        when(usuarioRepository.guardar(any())).thenReturn(guardado);

        Usuario resultado = authService.registrar(nuevo);

        assertEquals(2L, resultado.getId());
        assertEquals("encoded", resultado.getContrasena());
        verify(passwordEncoder).codificar("rawpass");
        verify(usuarioRepository).guardar(nuevo);
    }
}
