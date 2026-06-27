package com.hexagonal.spring.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/** Modelo de dominio que representa un rol o permiso del sistema. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Rol {
    private Long id;
    private String nombreRol;       // Nombre único del rol (e.g. ADMIN, USER)
    private String descripcion;
    private LocalDateTime fechaCreacion;
}
