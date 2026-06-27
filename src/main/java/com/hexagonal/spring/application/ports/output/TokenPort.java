package com.hexagonal.spring.application.ports.output;

import com.hexagonal.spring.domain.model.Usuario;

/** Puerto de salida: generación y validación de tokens JWT. */
public interface TokenPort {
    /** Crea un JWT firmado con los datos del usuario. */
    String generarToken(Usuario usuario);
    /** Extrae el correo (subject) del token sin validar. */
    String obtenerCorreoDelToken(String token);
    /** Verifica que el token sea válido (firma + vigencia). */
    boolean validarToken(String token);
}
