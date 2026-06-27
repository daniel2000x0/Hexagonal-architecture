package com.hexagonal.spring.infrastructure.adapters.output.email;

import com.hexagonal.spring.application.ports.output.EmailSenderPort;
import com.hexagonal.spring.domain.model.Usuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Adaptador de infraestructura para envío de emails.
 * Implementación actual: solo loguea (stub). Reemplazar con JavaMailSender en producción.
 */
@Component
public class EmailSenderAdapter implements EmailSenderPort {

    private static final Logger log = LoggerFactory.getLogger(EmailSenderAdapter.class);

    @Override
    public void enviarBienvenida(Usuario usuario) {
        // Simula el envío de un correo de bienvenida
        log.info("Enviando correo de bienvenida a: {}", usuario.getCorreo());
    }
}
