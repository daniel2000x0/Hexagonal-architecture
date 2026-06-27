package com.hexagonal.spring.application.ports.input;

import com.hexagonal.spring.domain.model.Usuario;

public interface ActualizarUsuarioUseCase {
    Usuario actualizar(Long id, Usuario usuario);
    void eliminar(Long id);
}
