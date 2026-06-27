package com.hexagonal.spring.infrastructure.adapters.output.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/** Repositorio Spring Data JPA para la entidad UsuarioEntity. */
public interface UsuarioJpaRepository extends JpaRepository<UsuarioEntity, Long> {
    /** Busca un usuario por su correo electrónico. */
    Optional<UsuarioEntity> findByCorreo(String correo);
}
