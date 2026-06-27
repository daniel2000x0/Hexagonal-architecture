package com.hexagonal.spring.unit;

import com.hexagonal.spring.domain.model.Rol;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.RolDTO;
import com.hexagonal.spring.infrastructure.adapters.input.rest.mapper.RolRestMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RolRestMapperTest {

    private final RolRestMapper mapper = new RolRestMapper();

    @Test
    @DisplayName("toDTO desde Rol domain → mapea correctamente")
    void toDTO() {
        Rol domain = new Rol(1L, "ADMIN", "Acceso total", null);

        RolDTO dto = mapper.toDTO(domain);

        assertEquals(1L, dto.getId());
        assertEquals("ADMIN", dto.getNombreRol());
        assertEquals("Acceso total", dto.getDescripcion());
    }

    @Test
    @DisplayName("toDomain desde RolDTO → mapea correctamente")
    void toDomain() {
        RolDTO dto = new RolDTO(null, "USER", "Usuario básico");

        Rol domain = mapper.toDomain(dto);

        assertNull(domain.getId());
        assertEquals("USER", domain.getNombreRol());
        assertEquals("Usuario básico", domain.getDescripcion());
    }
}
