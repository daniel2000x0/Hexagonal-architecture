package com.hexagonal.spring.application.ports.input;

import com.hexagonal.spring.domain.model.Rol;

import java.util.List;
import java.util.Optional;

public interface RolUseCase {
    List<Rol> listarTodos();
    Optional<Rol> buscarPorId(Long id);
    Optional<Rol> buscarPorNombre(String nombre);
    Rol crear(Rol rol);
    Rol actualizar(Long id, Rol rol);
    void eliminar(Long id);
}
