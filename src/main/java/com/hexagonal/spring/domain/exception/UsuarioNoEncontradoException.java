package com.hexagonal.spring.domain.exception;

/** Excepción de dominio lanzada cuando no se encuentra un usuario. */
public class UsuarioNoEncontradoException extends RuntimeException {

    public UsuarioNoEncontradoException(String mensaje) {
        super(mensaje);
    }

    public UsuarioNoEncontradoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
