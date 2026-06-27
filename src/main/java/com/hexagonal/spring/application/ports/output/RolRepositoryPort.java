package com.hexagonal.spring.application.ports.output;

import com.hexagonal.spring.domain.model.Rol;

import java.util.List;
import java.util.Optional;

public interface RolRepositoryPort {
    List<Rol> listarTodos();
    Optional<Rol> buscarPorId(Long id);
    Optional<Rol> buscarPorNombre(String nombre);
    Rol guardar(Rol rol);
    void eliminar(Long id);
}
