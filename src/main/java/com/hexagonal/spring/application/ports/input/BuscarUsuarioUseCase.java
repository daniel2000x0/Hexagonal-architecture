package com.hexagonal.spring.application.ports.input;

import com.hexagonal.spring.domain.model.Usuario;
import java.util.List;
import java.util.Optional;

public interface BuscarUsuarioUseCase {
    Optional<Usuario> buscarPorId(Long id);
    Optional<Usuario> buscarPorCorreo(String correo);
    List<Usuario> listarTodos();
}
