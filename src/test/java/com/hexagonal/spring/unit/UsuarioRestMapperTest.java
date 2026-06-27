package com.hexagonal.spring.unit;

import com.hexagonal.spring.domain.model.Rol;
import com.hexagonal.spring.domain.model.Usuario;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.ActualizarUsuarioDTO;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.UsuarioDTO;
import com.hexagonal.spring.infrastructure.adapters.input.rest.mapper.UsuarioRestMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioRestMapperTest {

    private final UsuarioRestMapper mapper = new UsuarioRestMapper();

    @Test
    @DisplayName("toDomain desde UsuarioDTO → mapea correctamente")
    void toDomainDesdeDTO() {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(1L);
        dto.setNombre("Test");
        dto.setCorreo("test@test.com");
        dto.setContrasena("pass");
        dto.setActivo(true);
        dto.setRoles(Set.of("USER"));

        Usuario usuario = mapper.toDomain(dto);

        assertEquals(1L, usuario.getId());
        assertEquals("Test", usuario.getNombre());
        assertEquals("test@test.com", usuario.getCorreo());
        assertTrue(usuario.isActivo());
        assertEquals(1, usuario.getRoles().size());
    }

    @Test
    @DisplayName("toDomain con id y ActualizarUsuarioDTO → mapea correctamente")
    void toDomainDesdeActualizarDTO() {
        ActualizarUsuarioDTO dto = new ActualizarUsuarioDTO();
        dto.setNombre("Actualizado");
        dto.setCorreo("actualizado@test.com");
        dto.setContrasena("nueva123");
        dto.setActivo(false);
        dto.setRoles(Set.of("ADMIN"));

        Usuario usuario = mapper.toDomain(5L, dto);

        assertEquals(5L, usuario.getId());
        assertEquals("Actualizado", usuario.getNombre());
        assertEquals("actualizado@test.com", usuario.getCorreo());
        assertEquals("nueva123", usuario.getContrasena());
        assertFalse(usuario.isActivo());
        assertEquals(1, usuario.getRoles().size());
        assertEquals("ADMIN", usuario.getRoles().iterator().next().getNombreRol());
    }

    @Test
    @DisplayName("toDTO desde Usuario domain → mapea correctamente")
    void toDTO() {
        Usuario usuario = new Usuario(1L, "Test", "test@test.com", "pass", true, null,
                Set.of(new Rol(1L, "USER", "Usuario", null)));

        UsuarioDTO dto = mapper.toDTO(usuario);

        assertEquals(1L, dto.getId());
        assertEquals("Test", dto.getNombre());
        assertEquals("test@test.com", dto.getCorreo());
        assertTrue(dto.isActivo());
        assertEquals(1, dto.getRoles().size());
        assertTrue(dto.getRoles().contains("USER"));
    }
}
