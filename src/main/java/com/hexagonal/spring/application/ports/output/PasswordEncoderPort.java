package com.hexagonal.spring.application.ports.output;

/** Puerto de salida: codificación y verificación de contraseñas. */
public interface PasswordEncoderPort {
    /** Codifica una contraseña en texto plano usando BCrypt. */
    String codificar(String contrasena);
    /** Compara una contraseña plana contra un hash BCrypt. */
    boolean coincidir(String contrasena, String contrasenaCodificada);
}
