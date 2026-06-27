package com.hexagonal.spring.infrastructure.adapters.input.rest.mapper;

import com.hexagonal.spring.domain.model.Rol;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.RolDTO;
import org.springframework.stereotype.Component;

@Component
public class RolRestMapper {

    public RolDTO toDTO(Rol domain) {
        return new RolDTO(domain.getId(), domain.getNombreRol(), domain.getDescripcion());
    }

    public Rol toDomain(RolDTO dto) {
        Rol rol = new Rol();
        rol.setNombreRol(dto.getNombreRol());
        rol.setDescripcion(dto.getDescripcion());
        return rol;
    }
}
