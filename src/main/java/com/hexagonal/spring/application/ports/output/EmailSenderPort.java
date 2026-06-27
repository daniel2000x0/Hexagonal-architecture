package com.hexagonal.spring.application.ports.output;

import com.hexagonal.spring.domain.model.Usuario;

/** Puerto de salida: envío de notificaciones por email. */
public interface EmailSenderPort {
    /** Envía un correo de bienvenida al usuario registrado. */
    void enviarBienvenida(Usuario usuario);
}
