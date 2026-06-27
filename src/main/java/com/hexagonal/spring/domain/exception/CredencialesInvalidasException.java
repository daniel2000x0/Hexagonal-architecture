package com.hexagonal.spring.domain.exception;

/** Excepción de dominio para credenciales incorrectas (login fallido). */
public class CredencialesInvalidasException extends RuntimeException {
    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}
