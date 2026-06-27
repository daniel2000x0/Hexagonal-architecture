package com.hexagonal.spring.application.services;

import com.hexagonal.spring.application.ports.input.RolUseCase;
import com.hexagonal.spring.application.ports.output.RolRepositoryPort;
import com.hexagonal.spring.domain.exception.RolNoEncontradoException;
import com.hexagonal.spring.domain.model.Rol;

import java.util.List;
import java.util.Optional;

public class RolService implements RolUseCase {

    private final RolRepositoryPort rolRepository;

    public RolService(RolRepositoryPort rolRepository) {
        this.rolRepository = rolRepository;
    }

    @Override
    public List<Rol> listarTodos() {
        return rolRepository.listarTodos();
    }

    @Override
    public Optional<Rol> buscarPorId(Long id) {
        return rolRepository.buscarPorId(id);
    }

    @Override
    public Optional<Rol> buscarPorNombre(String nombre) {
        return rolRepository.buscarPorNombre(nombre);
    }

    @Override
    public Rol crear(Rol rol) {
        return rolRepository.guardar(rol);
    }

    @Override
    public Rol actualizar(Long id, Rol rol) {
        Rol existente = rolRepository.buscarPorId(id)
                .orElseThrow(() -> new RolNoEncontradoException("Rol no encontrado con id: " + id));
        existente.setNombreRol(rol.getNombreRol());
        existente.setDescripcion(rol.getDescripcion());
        return rolRepository.guardar(existente);
    }

    @Override
    public void eliminar(Long id) {
        if (rolRepository.buscarPorId(id).isEmpty()) {
            throw new RolNoEncontradoException("Rol no encontrado con id: " + id);
        }
        rolRepository.eliminar(id);
    }
}
