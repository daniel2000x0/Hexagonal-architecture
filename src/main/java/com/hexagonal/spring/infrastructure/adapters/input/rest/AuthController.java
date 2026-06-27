package com.hexagonal.spring.infrastructure.adapters.input.rest;

import com.hexagonal.spring.application.ports.input.AutenticarUsuarioUseCase;
import com.hexagonal.spring.application.ports.input.RegistrarUsuarioUseCase;
import com.hexagonal.spring.domain.model.Usuario;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.AuthRequestDTO;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.AuthResponseDTO;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.RegisterRequestDTO;
import com.hexagonal.spring.infrastructure.adapters.input.rest.mapper.AuthRestMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST que expone los endpoints de autenticación.
 * Adaptador de entrada (inbound) en la arquitectura hexagonal.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AutenticarUsuarioUseCase autenticarUsuarioUseCase;
    private final RegistrarUsuarioUseCase registrarUsuarioUseCase;
    private final AuthRestMapper mapper;

    public AuthController(AutenticarUsuarioUseCase autenticarUsuarioUseCase,
                          RegistrarUsuarioUseCase registrarUsuarioUseCase,
                          AuthRestMapper mapper) {
        this.autenticarUsuarioUseCase = autenticarUsuarioUseCase;
        this.registrarUsuarioUseCase = registrarUsuarioUseCase;
        this.mapper = mapper;
    }

    /**
     * POST /api/auth/login
     * Autentica al usuario con correo y contraseña, devuelve un JWT.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody AuthRequestDTO request) {
        String token = autenticarUsuarioUseCase.autenticar(request.getCorreo(), request.getContrasena());
        return ResponseEntity.ok(new AuthResponseDTO(token, "Bearer"));
    }

    /**
     * POST /api/auth/register
     * Registra un nuevo usuario (codifica la contraseña) y devuelve un JWT.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequestDTO request) {
        Usuario domain = mapper.toDomain(request);
        Usuario creado = registrarUsuarioUseCase.registrar(domain);
        // Auto-login después del registro
        String token = autenticarUsuarioUseCase.autenticar(creado.getCorreo(), request.getContrasena());
        return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponseDTO(token, "Bearer"));
    }
}
