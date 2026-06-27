package com.hexagonal.spring.unit;

import com.hexagonal.spring.domain.model.Rol;
import com.hexagonal.spring.domain.model.Usuario;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.RegisterRequestDTO;
import com.hexagonal.spring.infrastructure.adapters.input.rest.mapper.AuthRestMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AuthRestMapperTest {

    private final AuthRestMapper mapper = new AuthRestMapper();

    @Test
    @DisplayName("toDomain con roles → mapea correctamente")
    void toDomainConRoles() {
        RegisterRequestDTO dto = new RegisterRequestDTO();
        dto.setNombre("Juan");
        dto.setCorreo("juan@test.com");
        dto.setContrasena("pass123");
        dto.setRoles(Set.of("USER", "ADMIN"));

        Usuario usuario = mapper.toDomain(dto);

        assertEquals("Juan", usuario.getNombre());
        assertEquals("juan@test.com", usuario.getCorreo());
        assertEquals("pass123", usuario.getContrasena());
        assertTrue(usuario.isActivo());
        assertNull(usuario.getId());
        assertNull(usuario.getFechaRegistro());
        assertNotNull(usuario.getRoles());
        assertEquals(2, usuario.getRoles().size());
        assertTrue(usuario.getRoles().stream().map(Rol::getNombreRol).anyMatch(n -> n.equals("USER")));
        assertTrue(usuario.getRoles().stream().map(Rol::getNombreRol).anyMatch(n -> n.equals("ADMIN")));
    }

    @Test
    @DisplayName("toDomain sin roles → devuelve set vacío")
    void toDomainSinRoles() {
        RegisterRequestDTO dto = new RegisterRequestDTO();
        dto.setNombre("Juan");
        dto.setCorreo("juan@test.com");
        dto.setContrasena("pass123");

        Usuario usuario = mapper.toDomain(dto);

        assertNotNull(usuario.getRoles());
        assertTrue(usuario.getRoles().isEmpty());
    }
}
