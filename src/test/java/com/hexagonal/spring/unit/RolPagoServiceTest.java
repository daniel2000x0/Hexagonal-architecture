package com.hexagonal.spring.unit;

import com.hexagonal.spring.application.ports.output.RolPagoRepositoryPort;
import com.hexagonal.spring.application.services.RolPagoService;
import com.hexagonal.spring.domain.enums.EstadoRolPago;
import com.hexagonal.spring.domain.enums.TipoDetalleRol;
import com.hexagonal.spring.domain.exception.RolPagoNoEncontradoException;
import com.hexagonal.spring.domain.model.RolPago;
import com.hexagonal.spring.domain.model.RolPagoDetalle;
import com.hexagonal.spring.domain.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RolPagoServiceTest {

    @Mock private RolPagoRepositoryPort rolPagoRepository;

    private RolPagoService rolPagoService;
    private RolPago nomina;

    @BeforeEach
    void setUp() {
        rolPagoService = new RolPagoService(rolPagoRepository);
        Usuario usuario = new Usuario(1L, "Test", "test@test.com", "pass", true, null, null);
        nomina = new RolPago(1L, usuario, 6, 2026,
                new BigDecimal("3000"), new BigDecimal("500"), new BigDecimal("2500"),
                LocalDate.of(2026, 6, 15), EstadoRolPago.Pendiente,
                List.of(
                        new RolPagoDetalle(null, TipoDetalleRol.Ingreso, "Sueldo", new BigDecimal("3000")),
                        new RolPagoDetalle(null, TipoDetalleRol.Egreso, "Impuesto", new BigDecimal("500"))
                ));
    }

    @Test
    @DisplayName("listarTodos → devuelve lista de nóminas")
    void listarTodos() {
        when(rolPagoRepository.listarTodos()).thenReturn(List.of(nomina));

        var resultado = rolPagoService.listarTodos();

        assertEquals(1, resultado.size());
        assertEquals(6, resultado.getFirst().getMes());
    }

    @Test
    @DisplayName("buscarPorId existente → devuelve nómina")
    void buscarPorIdExistente() {
        when(rolPagoRepository.buscarPorId(1L)).thenReturn(Optional.of(nomina));

        var resultado = rolPagoService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals(1L, resultado.get().getId());
    }

    @Test
    @DisplayName("buscarPorId inexistente → devuelve vacío")
    void buscarPorIdInexistente() {
        when(rolPagoRepository.buscarPorId(999L)).thenReturn(Optional.empty());

        var resultado = rolPagoService.buscarPorId(999L);

        assertFalse(resultado.isPresent());
    }

    @Test
    @DisplayName("buscarPorUsuarioId → devuelve nóminas del usuario")
    void buscarPorUsuarioId() {
        when(rolPagoRepository.buscarPorUsuarioId(1L)).thenReturn(List.of(nomina));

        var resultado = rolPagoService.buscarPorUsuarioId(1L);

        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("buscarPorUsuarioId sin resultados → devuelve lista vacía")
    void buscarPorUsuarioIdSinResultados() {
        when(rolPagoRepository.buscarPorUsuarioId(999L)).thenReturn(List.of());

        var resultado = rolPagoService.buscarPorUsuarioId(999L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("crear nómina → guarda y devuelve")
    void crearExitoso() {
        when(rolPagoRepository.guardar(nomina)).thenReturn(nomina);

        var resultado = rolPagoService.crear(nomina);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(rolPagoRepository).guardar(nomina);
    }

    @Test
    @DisplayName("actualizar nómina existente → modifica datos")
    void actualizarExitoso() {
        RolPago actualizado = new RolPago(null, null, 7, 2026,
                new BigDecimal("4000"), new BigDecimal("600"), null,
                LocalDate.of(2026, 7, 15), EstadoRolPago.Pagado, List.of());
        when(rolPagoRepository.buscarPorId(1L)).thenReturn(Optional.of(nomina));
        when(rolPagoRepository.guardar(any())).thenAnswer(i -> i.getArgument(0));

        var resultado = rolPagoService.actualizar(1L, actualizado);

        assertEquals(7, resultado.getMes());
        assertEquals(2026, resultado.getAnio());
        assertEquals(EstadoRolPago.Pagado, resultado.getEstado());
    }

    @Test
    @DisplayName("actualizar nómina inexistente → lanza RolPagoNoEncontradoException")
    void actualizarInexistente() {
        when(rolPagoRepository.buscarPorId(999L)).thenReturn(Optional.empty());

        assertThrows(RolPagoNoEncontradoException.class,
                () -> rolPagoService.actualizar(999L, new RolPago()));
    }

    @Test
    @DisplayName("eliminar nómina existente → elimina")
    void eliminarExitoso() {
        when(rolPagoRepository.buscarPorId(1L)).thenReturn(Optional.of(nomina));

        rolPagoService.eliminar(1L);

        verify(rolPagoRepository).eliminar(1L);
    }

    @Test
    @DisplayName("eliminar nómina inexistente → lanza RolPagoNoEncontradoException")
    void eliminarInexistente() {
        when(rolPagoRepository.buscarPorId(999L)).thenReturn(Optional.empty());

        assertThrows(RolPagoNoEncontradoException.class, () -> rolPagoService.eliminar(999L));
        verify(rolPagoRepository, never()).eliminar(any());
    }
}
