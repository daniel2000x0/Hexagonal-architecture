package com.hexagonal.spring.application.ports.output;

import com.hexagonal.spring.domain.model.Usuario;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepositoryPort {
    Usuario guardar(Usuario usuario);
    Optional<Usuario> buscarPorId(Long id);
    Optional<Usuario> buscarPorCorreo(String correo);
    List<Usuario> listarTodos();
    void eliminar(Long id);
}
