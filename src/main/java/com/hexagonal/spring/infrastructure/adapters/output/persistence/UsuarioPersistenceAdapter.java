package com.hexagonal.spring.infrastructure.adapters.output.persistence;

import com.hexagonal.spring.application.ports.output.UsuarioRepositoryPort;
import com.hexagonal.spring.domain.model.Rol;
import com.hexagonal.spring.domain.model.Usuario;
import com.hexagonal.spring.infrastructure.adapters.output.persistence.mapper.UsuarioPersistenceMapper;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Adaptador de infraestructura que implementa UsuarioRepositoryPort
 * usando Spring Data JPA como mecanismo de persistencia.
 */
@Component
public class UsuarioPersistenceAdapter implements UsuarioRepositoryPort {

    private final UsuarioJpaRepository repository;
    private final UsuarioPersistenceMapper mapper;
    private final RolJpaRepository rolRepo;  // Para resolver nombres de rol a entidades persistentes

    public UsuarioPersistenceAdapter(UsuarioJpaRepository repository, UsuarioPersistenceMapper mapper,
                                     RolJpaRepository rolRepo) {
        this.repository = repository;
        this.mapper = mapper;
        this.rolRepo = rolRepo;
    }

    @Override
    public Usuario guardar(Usuario usuario) {
        // Resolver roles por nombre: si el rol no tiene ID, buscarlo en BD
        if (usuario.getRoles() != null) {
            Set<Rol> rolesResueltos = usuario.getRoles().stream()
                    .map(r -> {
                        if (r.getId() == null && r.getNombreRol() != null) {
                            return rolRepo.findByNombreRol(r.getNombreRol())
                                    .map(rl -> new Rol(rl.getId(), rl.getNombreRol(), rl.getDescripcion(), rl.getFechaCreacion()))
                                    .orElse(r);
                        }
                        return r;
                    })
                    .collect(Collectors.toSet());
            usuario.setRoles(rolesResueltos);
        }

        UsuarioEntity entity = mapper.toEntity(usuario);
        UsuarioEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Usuario> buscarPorCorreo(String correo) {
        return repository.findByCorreo(correo).map(mapper::toDomain);
    }

    @Override
    public List<Usuario> listarTodos() {
        return repository.findAll().stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}
