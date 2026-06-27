package com.hexagonal.spring.unit;

import com.hexagonal.spring.application.ports.output.EmailSenderPort;
import com.hexagonal.spring.application.ports.output.UsuarioRepositoryPort;
import com.hexagonal.spring.application.services.UsuarioService;
import com.hexagonal.spring.domain.exception.CorreoDuplicadoException;
import com.hexagonal.spring.domain.exception.UsuarioNoEncontradoException;
import com.hexagonal.spring.domain.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock private UsuarioRepositoryPort usuarioRepository;
    @Mock private EmailSenderPort emailSender;

    private UsuarioService usuarioService;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuarioService = new UsuarioService(usuarioRepository, emailSender);
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Test");
        usuario.setCorreo("test@test.com");
        usuario.setActivo(true);
    }

    @Test
    @DisplayName("crear usuario con correo no duplicado → guarda y envía email")
    void crearExitoso() {
        when(usuarioRepository.buscarPorCorreo("test@test.com")).thenReturn(Optional.empty());
        when(usuarioRepository.guardar(usuario)).thenReturn(usuario);

        Usuario resultado = usuarioService.crear(usuario);

        assertNotNull(resultado);
        verify(emailSender).enviarBienvenida(usuario);
    }

    @Test
    @DisplayName("crear usuario con correo duplicado → lanza CorreoDuplicadoException")
    void crearCorreoDuplicado() {
        when(usuarioRepository.buscarPorCorreo("test@test.com")).thenReturn(Optional.of(usuario));

        assertThrows(CorreoDuplicadoException.class, () -> usuarioService.crear(usuario));
        verify(usuarioRepository, never()).guardar(any());
        verify(emailSender, never()).enviarBienvenida(any());
    }

    @Test
    @DisplayName("buscarPorId existente → devuelve usuario")
    void buscarPorIdExistente() {
        when(usuarioRepository.buscarPorId(1L)).thenReturn(Optional.of(usuario));

        Optional<Usuario> resultado = usuarioService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals("Test", resultado.get().getNombre());
    }

    @Test
    @DisplayName("buscarPorId inexistente → devuelve vacío")
    void buscarPorIdInexistente() {
        when(usuarioRepository.buscarPorId(999L)).thenReturn(Optional.empty());

        Optional<Usuario> resultado = usuarioService.buscarPorId(999L);

        assertFalse(resultado.isPresent());
    }

    @Test
    @DisplayName("listarTodos → devuelve lista")
    void listarTodos() {
        when(usuarioRepository.listarTodos()).thenReturn(List.of(usuario));

        List<Usuario> lista = usuarioService.listarTodos();

        assertEquals(1, lista.size());
    }

    @Test
    @DisplayName("actualizar usuario existente → modifica datos")
    void actualizarExitoso() {
        Usuario actualizado = new Usuario();
        actualizado.setNombre("Nuevo Nombre");
        actualizado.setCorreo("nuevo@test.com");
        actualizado.setActivo(false);

        when(usuarioRepository.buscarPorId(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.buscarPorCorreo("nuevo@test.com")).thenReturn(Optional.empty());
        when(usuarioRepository.guardar(any())).thenAnswer(i -> i.getArgument(0));

        Usuario resultado = usuarioService.actualizar(1L, actualizado);

        assertEquals("Nuevo Nombre", resultado.getNombre());
        assertEquals("nuevo@test.com", resultado.getCorreo());
        assertFalse(resultado.isActivo());
    }

    @Test
    @DisplayName("actualizar usuario inexistente → lanza UsuarioNoEncontradoException")
    void actualizarInexistente() {
        when(usuarioRepository.buscarPorId(999L)).thenReturn(Optional.empty());

        assertThrows(UsuarioNoEncontradoException.class,
                () -> usuarioService.actualizar(999L, new Usuario()));
    }

    @Test
    @DisplayName("eliminar usuario existente → elimina")
    void eliminarExitoso() {
        when(usuarioRepository.buscarPorId(1L)).thenReturn(Optional.of(usuario));

        usuarioService.eliminar(1L);

        verify(usuarioRepository).eliminar(1L);
    }

    @Test
    @DisplayName("eliminar usuario inexistente → lanza UsuarioNoEncontradoException")
    void eliminarInexistente() {
        when(usuarioRepository.buscarPorId(999L)).thenReturn(Optional.empty());

        assertThrows(UsuarioNoEncontradoException.class, () -> usuarioService.eliminar(999L));
        verify(usuarioRepository, never()).eliminar(any());
    }
}
