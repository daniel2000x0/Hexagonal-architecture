package com.hexagonal.spring.application.ports.input;

/** Puerto de entrada: caso de uso para autenticar (login) un usuario. */
public interface AutenticarUsuarioUseCase {
    /** Valida credenciales y devuelve un JWT si son correctas. */
    String autenticar(String correo, String contrasena);
}
