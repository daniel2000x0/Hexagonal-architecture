package com.hexagonal.spring.infrastructure.config;

import com.hexagonal.spring.application.ports.output.EmailSenderPort;
import com.hexagonal.spring.application.ports.output.PasswordEncoderPort;
import com.hexagonal.spring.application.ports.output.RolPagoRepositoryPort;
import com.hexagonal.spring.application.ports.output.RolRepositoryPort;
import com.hexagonal.spring.application.ports.output.TokenPort;
import com.hexagonal.spring.application.ports.output.UsuarioRepositoryPort;
import com.hexagonal.spring.application.services.AuthService;
import com.hexagonal.spring.application.services.RolPagoService;
import com.hexagonal.spring.application.services.RolService;
import com.hexagonal.spring.application.services.UsuarioService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public UsuarioService usuarioService(UsuarioRepositoryPort usuarioRepository,
                                         EmailSenderPort emailSender) {
        return new UsuarioService(usuarioRepository, emailSender);
    }

    @Bean
    public AuthService authService(UsuarioRepositoryPort usuarioRepository,
                                   PasswordEncoderPort passwordEncoder,
                                   TokenPort tokenPort) {
        return new AuthService(usuarioRepository, passwordEncoder, tokenPort);
    }

    @Bean
    public RolService rolService(RolRepositoryPort rolRepository) {
        return new RolService(rolRepository);
    }

    @Bean
    public RolPagoService rolPagoService(RolPagoRepositoryPort rolPagoRepository) {
        return new RolPagoService(rolPagoRepository);
    }
}
