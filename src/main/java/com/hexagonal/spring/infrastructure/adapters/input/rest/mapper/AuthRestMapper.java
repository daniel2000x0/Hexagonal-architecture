package com.hexagonal.spring.infrastructure.adapters.input.rest.mapper;

import com.hexagonal.spring.domain.model.Rol;
import com.hexagonal.spring.domain.model.Usuario;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.RegisterRequestDTO;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

/** Mapper que convierte DTOs de registro a objetos de dominio Usuario. */
@Component
public class AuthRestMapper {

    /** Convierte RegisterRequestDTO a Usuario de dominio, activo por defecto. */
    public Usuario toDomain(RegisterRequestDTO dto) {
        Set<Rol> roles = dto.getRoles() != null
                ? dto.getRoles().stream().map(nombre -> {
                    Rol r = new Rol();
                    r.setNombreRol(nombre);
                    return r;
                }).collect(Collectors.toSet())
                : Collections.emptySet();

        // id=null, fechaRegistro=null (se asignan en BD y @PrePersist)
        return new Usuario(null, dto.getNombre(), dto.getCorreo(),
                dto.getContrasena(), true, null, roles);
    }
}
