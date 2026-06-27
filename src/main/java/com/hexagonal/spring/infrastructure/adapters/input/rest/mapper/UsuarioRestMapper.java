package com.hexagonal.spring.infrastructure.adapters.input.rest.mapper;

import com.hexagonal.spring.domain.model.Rol;
import com.hexagonal.spring.domain.model.Usuario;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.ActualizarUsuarioDTO;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.UsuarioDTO;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

/** Mapper que convierte entre UsuarioDTO y Usuario de dominio. */
@Component
public class UsuarioRestMapper {

    /** Convierte un UsuarioDTO (JSON) a un Usuario de dominio. */
    public Usuario toDomain(UsuarioDTO dto) {
        Set<Rol> roles = dto.getRoles() != null
                ? dto.getRoles().stream().map(nombre -> {
                    Rol r = new Rol();
                    r.setNombreRol(nombre);
                    return r;
                }).collect(Collectors.toSet())
                : Collections.emptySet();

        return new Usuario(
                dto.getId(),
                dto.getNombre(),
                dto.getCorreo(),
                dto.getContrasena(),
                dto.isActivo(),
                null,
                roles
        );
    }

    public Usuario toDomain(Long id, ActualizarUsuarioDTO dto) {
        Set<Rol> roles = dto.getRoles() != null
                ? dto.getRoles().stream().map(nombre -> {
                    Rol r = new Rol();
                    r.setNombreRol(nombre);
                    return r;
                }).collect(Collectors.toSet())
                : Collections.emptySet();

        return new Usuario(
                id,
                dto.getNombre(),
                dto.getCorreo(),
                dto.getContrasena() != null ? dto.getContrasena() : "",
                dto.getActivo() != null ? dto.getActivo() : true,
                null,
                roles
        );
    }

    /** Convierte un Usuario de dominio a UsuarioDTO (JSON). */
    public UsuarioDTO toDTO(Usuario domain) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(domain.getId());
        dto.setNombre(domain.getNombre());
        dto.setCorreo(domain.getCorreo());
        dto.setContrasena(domain.getContrasena());
        dto.setActivo(domain.isActivo());

        if (domain.getRoles() != null) {
            dto.setRoles(domain.getRoles().stream()
                    .map(Rol::getNombreRol)
                    .collect(Collectors.toSet()));
        }

        return dto;
    }
}
