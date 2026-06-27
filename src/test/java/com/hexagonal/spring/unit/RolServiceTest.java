package com.hexagonal.spring.unit;

import com.hexagonal.spring.application.ports.output.RolRepositoryPort;
import com.hexagonal.spring.application.services.RolService;
import com.hexagonal.spring.domain.exception.RolNoEncontradoException;
import com.hexagonal.spring.domain.model.Rol;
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
class RolServiceTest {

    @Mock private RolRepositoryPort rolRepository;

    private RolService rolService;
    private Rol rol;

    @BeforeEach
    void setUp() {
        rolService = new RolService(rolRepository);
        rol = new Rol(1L, "ADMIN", "Acceso total", null);
    }

    @Test
    @DisplayName("listarTodos → devuelve lista de roles")
    void listarTodos() {
        when(rolRepository.listarTodos()).thenReturn(List.of(rol));

        List<Rol> resultado = rolService.listarTodos();

        assertEquals(1, resultado.size());
        assertEquals("ADMIN", resultado.getFirst().getNombreRol());
    }

    @Test
    @DisplayName("buscarPorId existente → devuelve rol")
    void buscarPorIdExistente() {
        when(rolRepository.buscarPorId(1L)).thenReturn(Optional.of(rol));

        Optional<Rol> resultado = rolService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals("ADMIN", resultado.get().getNombreRol());
    }

    @Test
    @DisplayName("buscarPorId inexistente → devuelve vacío")
    void buscarPorIdInexistente() {
        when(rolRepository.buscarPorId(999L)).thenReturn(Optional.empty());

        Optional<Rol> resultado = rolService.buscarPorId(999L);

        assertFalse(resultado.isPresent());
    }

    @Test
    @DisplayName("buscarPorNombre existente → devuelve rol")
    void buscarPorNombreExistente() {
        when(rolRepository.buscarPorNombre("ADMIN")).thenReturn(Optional.of(rol));

        Optional<Rol> resultado = rolService.buscarPorNombre("ADMIN");

        assertTrue(resultado.isPresent());
    }

    @Test
    @DisplayName("buscarPorNombre inexistente → devuelve vacío")
    void buscarPorNombreInexistente() {
        when(rolRepository.buscarPorNombre("FAKE")).thenReturn(Optional.empty());

        Optional<Rol> resultado = rolService.buscarPorNombre("FAKE");

        assertFalse(resultado.isPresent());
    }

    @Test
    @DisplayName("crear rol → guarda y devuelve")
    void crearExitoso() {
        Rol nuevo = new Rol(null, "RH", "Recursos Humanos", null);
        when(rolRepository.guardar(nuevo)).thenReturn(new Rol(2L, "RH", "Recursos Humanos", null));

        Rol resultado = rolService.crear(nuevo);

        assertEquals(2L, resultado.getId());
        assertEquals("RH", resultado.getNombreRol());
        verify(rolRepository).guardar(nuevo);
    }

    @Test
    @DisplayName("actualizar rol existente → modifica datos")
    void actualizarExitoso() {
        Rol actualizado = new Rol(null, "SUPER_ADMIN", "Acceso súper", null);
        when(rolRepository.buscarPorId(1L)).thenReturn(Optional.of(rol));
        when(rolRepository.guardar(any())).thenAnswer(i -> i.getArgument(0));

        Rol resultado = rolService.actualizar(1L, actualizado);

        assertEquals("SUPER_ADMIN", resultado.getNombreRol());
        assertEquals("Acceso súper", resultado.getDescripcion());
    }

    @Test
    @DisplayName("actualizar rol inexistente → lanza RolNoEncontradoException")
    void actualizarInexistente() {
        when(rolRepository.buscarPorId(999L)).thenReturn(Optional.empty());

        assertThrows(RolNoEncontradoException.class,
                () -> rolService.actualizar(999L, new Rol()));
    }

    @Test
    @DisplayName("eliminar rol existente → elimina")
    void eliminarExitoso() {
        when(rolRepository.buscarPorId(1L)).thenReturn(Optional.of(rol));

        rolService.eliminar(1L);

        verify(rolRepository).eliminar(1L);
    }

    @Test
    @DisplayName("eliminar rol inexistente → lanza RolNoEncontradoException")
    void eliminarInexistente() {
        when(rolRepository.buscarPorId(999L)).thenReturn(Optional.empty());

        assertThrows(RolNoEncontradoException.class, () -> rolService.eliminar(999L));
        verify(rolRepository, never()).eliminar(any());
    }
}
