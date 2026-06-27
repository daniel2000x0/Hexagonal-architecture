package com.hexagonal.spring.infrastructure.adapters.output.persistence.rolpago;

import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio Spring Data JPA para la entidad RolPagoEntity. */
public interface RolPagoJpaRepository extends JpaRepository<RolPagoEntity, Long> {
    java.util.List<RolPagoEntity> findByUsuarioId(Long usuarioId);
}
