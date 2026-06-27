package com.hexagonal.spring.domain.enums;

/** Estados posibles de una nómina o rol de pago. */
public enum EstadoRolPago {
    Pendiente,    // Nómina emitida pero no pagada
    Pagado,       // Nómina pagada al usuario
    Anulado       // Nómina cancelada
}
