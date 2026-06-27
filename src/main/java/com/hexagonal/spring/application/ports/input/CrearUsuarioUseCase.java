package com.hexagonal.spring.application.ports.input;

import com.hexagonal.spring.domain.model.Usuario;

/** Puerto de entrada: caso de uso para crear un usuario (sin codificar password). */
public interface CrearUsuarioUseCase {
    Usuario crear(Usuario usuario);
}
