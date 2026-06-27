package com.hexagonal.spring.infrastructure.adapters.output.persistence.mapper;

import com.hexagonal.spring.domain.model.Rol;
import com.hexagonal.spring.domain.model.Usuario;
import com.hexagonal.spring.infrastructure.adapters.output.persistence.RolEntity;
import com.hexagonal.spring.infrastructure.adapters.output.persistence.UsuarioEntity;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Mapper que convierte entre el modelo de dominio (Usuario)
 * y la entidad JPA (UsuarioEntity), manteniendo el aislamiento
 * entre capas.
 */
@Component
public class UsuarioPersistenceMapper {

    /** Convierte un Usuario (dominio) a UsuarioEntity (JPA). */
    public UsuarioEntity toEntity(Usuario domain) {
        Set<RolEntity> roles = domain.getRoles() != null
                ? domain.getRoles().stream().map(this::toRolEntity).collect(Collectors.toSet())
                : Collections.emptySet();

        return new UsuarioEntity(
                domain.getId(),
                domain.getNombre(),
                domain.getCorreo(),
                domain.getContrasena(),
                domain.isActivo(),
                domain.getFechaRegistro(),
                roles
        );
    }

    /** Convierte un UsuarioEntity (JPA) a Usuario (dominio). */
    public Usuario toDomain(UsuarioEntity entity) {
        Set<Rol> roles = entity.getRoles() != null
                ? entity.getRoles().stream().map(this::toRolDomain).collect(Collectors.toSet())
                : Collections.emptySet();

        return new Usuario(
                entity.getId(),
                entity.getNombre(),
                entity.getCorreo(),
                entity.getContrasena(),
                entity.isActivo(),
                entity.getFechaRegistro(),
                roles
        );
    }

    private RolEntity toRolEntity(Rol domain) {
        return new RolEntity(
                domain.getId(),
                domain.getNombreRol(),
                domain.getDescripcion(),
                domain.getFechaCreacion()
        );
    }

    private Rol toRolDomain(RolEntity entity) {
        return new Rol(
                entity.getId(),
                entity.getNombreRol(),
                entity.getDescripcion(),
                entity.getFechaCreacion()
        );
    }
}
