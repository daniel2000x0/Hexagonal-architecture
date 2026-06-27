package com.hexagonal.spring.application.ports.input;

import com.hexagonal.spring.domain.model.Usuario;

/** Puerto de entrada: caso de uso para registrar un nuevo usuario. */
public interface RegistrarUsuarioUseCase {
    /** Codifica la contraseña y persiste el usuario. */
    Usuario registrar(Usuario usuario);
}
