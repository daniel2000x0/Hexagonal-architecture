package com.hexagonal.spring.infrastructure.adapters.output.persistence;

import com.hexagonal.spring.application.ports.output.RolRepositoryPort;
import com.hexagonal.spring.domain.model.Rol;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class RolPersistenceAdapter implements RolRepositoryPort {

    private final RolJpaRepository repository;

    public RolPersistenceAdapter(RolJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Rol> listarTodos() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Rol> buscarPorId(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Rol> buscarPorNombre(String nombre) {
        return repository.findByNombreRol(nombre).map(this::toDomain);
    }

    @Override
    public Rol guardar(Rol rol) {
        RolEntity entity = toEntity(rol);
        RolEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public void eliminar(Long id) {
        repository.deleteById(id);
    }

    private RolEntity toEntity(Rol domain) {
        return new RolEntity(domain.getId(), domain.getNombreRol(), domain.getDescripcion(), domain.getFechaCreacion());
    }

    private Rol toDomain(RolEntity entity) {
        return new Rol(entity.getId(), entity.getNombreRol(), entity.getDescripcion(), entity.getFechaCreacion());
    }
}
