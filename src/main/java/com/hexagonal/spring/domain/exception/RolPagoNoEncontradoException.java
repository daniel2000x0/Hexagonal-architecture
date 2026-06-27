package com.hexagonal.spring.domain.exception;

public class RolPagoNoEncontradoException extends RuntimeException {
    public RolPagoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
