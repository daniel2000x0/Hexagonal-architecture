package com.hexagonal.spring.integration;

import com.hexagonal.spring.ProyectoApplication;
import com.hexagonal.spring.infrastructure.adapters.output.persistence.RolJpaRepository;
import com.hexagonal.spring.infrastructure.adapters.output.persistence.UsuarioJpaRepository;
import com.hexagonal.spring.infrastructure.adapters.output.persistence.rolpago.RolPagoJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifica que el DataSeeder haya poblado correctamente las tablas.
 */
@SpringBootTest(classes = ProyectoApplication.class)
@ActiveProfiles("test")
class DataSeederTest {

    @Autowired
    private RolJpaRepository rolRepo;

    @Autowired
    private UsuarioJpaRepository usuarioRepo;

    @Autowired
    private RolPagoJpaRepository rolPagoRepo;

    @Test
    @DisplayName("DataSeeder debe haber creado al menos 2 roles (ADMIN, USER)")
    void testRolesCreados() {
        assertTrue(rolRepo.count() >= 2, "Debe existir al menos ADMIN y USER");
    }

    @Test
    @DisplayName("DataSeeder debe haber creado al menos 1 usuario")
    void testUsuariosCreados() {
        assertTrue(usuarioRepo.count() >= 1, "Debe existir al menos un usuario");
        var admin = usuarioRepo.findByCorreo("admin@hexagonal.com");
        assertTrue(admin.isPresent(), "El usuario admin debe existir");
        assertEquals("Admin Sistema", admin.get().getNombre());
    }

    @Test
    @DisplayName("El usuario admin debe tener el rol ADMIN")
    void testAdminTieneRolAdmin() {
        var admin = usuarioRepo.findByCorreo("admin@hexagonal.com");
        assertTrue(admin.isPresent());
        boolean tieneAdmin = admin.get().getRoles().stream()
                .anyMatch(r -> "ADMIN".equals(r.getNombreRol()));
        assertTrue(tieneAdmin, "El admin debe tener el rol ADMIN");
    }

    @Test
    @DisplayName("DataSeeder debe haber creado nóminas demo")
    void testNominasCreadas() {
        assertTrue(rolPagoRepo.count() >= 1, "Debe existir al menos una nómina demo");
    }
}
