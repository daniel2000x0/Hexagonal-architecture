package com.hexagonal.spring.unit;

import com.hexagonal.spring.domain.enums.EstadoRolPago;
import com.hexagonal.spring.domain.enums.TipoDetalleRol;
import com.hexagonal.spring.domain.model.RolPago;
import com.hexagonal.spring.domain.model.RolPagoDetalle;
import com.hexagonal.spring.domain.model.Usuario;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.CrearRolPagoDTO;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.RolPagoDTO;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.RolPagoDetalleDTO;
import com.hexagonal.spring.infrastructure.adapters.input.rest.mapper.RolPagoRestMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RolPagoRestMapperTest {

    private final RolPagoRestMapper mapper = new RolPagoRestMapper();

    @Test
    @DisplayName("toDTO desde RolPago domain → mapea correctamente")
    void toDTO() {
        Usuario usuario = new Usuario(1L, "Juan", null, null, false, null, null);
        RolPago domain = new RolPago(1L, usuario, 6, 2026,
                new BigDecimal("3000"), new BigDecimal("500"), new BigDecimal("2500"),
                LocalDate.of(2026, 6, 15), EstadoRolPago.Pendiente,
                List.of(new RolPagoDetalle(10L, TipoDetalleRol.Ingreso, "Sueldo", new BigDecimal("3000"))));

        RolPagoDTO dto = mapper.toDTO(domain);

        assertEquals(1L, dto.getId());
        assertEquals(1L, dto.getUsuarioId());
        assertEquals("Juan", dto.getUsuarioNombre());
        assertEquals(6, dto.getMes());
        assertEquals(2026, dto.getAnio());
        assertEquals(new BigDecimal("3000"), dto.getTotalIngresos());
        assertEquals(new BigDecimal("500"), dto.getTotalEgresos());
        assertEquals(new BigDecimal("2500"), dto.getNetoARecibir());
        assertEquals(EstadoRolPago.Pendiente, dto.getEstado());
        assertEquals(1, dto.getDetalles().size());
        assertEquals("Sueldo", dto.getDetalles().getFirst().getConcepto());
    }

    @Test
    @DisplayName("toDomain desde CrearRolPagoDTO → mapea correctamente")
    void toDomain() {
        Usuario usuario = new Usuario(2L, "María", null, null, false, null, null);
        CrearRolPagoDTO dto = new CrearRolPagoDTO(2L, 7, 2026, null, null,
                List.of(
                        new RolPagoDetalleDTO(null, TipoDetalleRol.Ingreso, "Sueldo", new BigDecimal("2500")),
                        new RolPagoDetalleDTO(null, TipoDetalleRol.Egreso, "ISR", new BigDecimal("300"))
                ));

        RolPago domain = mapper.toDomain(dto, usuario);

        assertEquals(usuario, domain.getUsuario());
        assertEquals(7, domain.getMes());
        assertEquals(2026, domain.getAnio());
        assertEquals(LocalDate.now(), domain.getFechaEmision());
        assertEquals(EstadoRolPago.Pendiente, domain.getEstado());
        assertEquals(new BigDecimal("2500"), domain.getTotalIngresos());
        assertEquals(new BigDecimal("300"), domain.getTotalEgresos());
        assertEquals(2, domain.getDetalles().size());
    }

    @Test
    @DisplayName("toDomain sin detalles → totales en cero")
    void toDomainSinDetalles() {
        Usuario usuario = new Usuario(1L, "Test", null, null, false, null, null);
        CrearRolPagoDTO dto = new CrearRolPagoDTO(1L, 1, 2026, null, null, List.of());

        RolPago domain = mapper.toDomain(dto, usuario);

        assertEquals(BigDecimal.ZERO, domain.getTotalIngresos());
        assertEquals(BigDecimal.ZERO, domain.getTotalEgresos());
        assertTrue(domain.getDetalles().isEmpty());
    }
}
