package com.hexagonal.spring.domain.exception;

public class RolNoEncontradoException extends RuntimeException {
    public RolNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
