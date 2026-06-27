package com.hexagonal.spring.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.Set;

/** Modelo de dominio que representa un usuario del sistema. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {
    private Long id;
    private String nombre;
    private String correo;             // Identificador único para login
    private String contrasena;         // Almacenada como hash BCrypt
    private boolean activo;            // Si el usuario está habilitado
    private LocalDateTime fechaRegistro;
    private Set<Rol> roles;            // Roles asignados (e.g. ADMIN, USER)
}
