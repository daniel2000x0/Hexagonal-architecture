package com.hexagonal.spring.infrastructure.adapters.input.rest.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/** DTO para la respuesta de autenticación (contiene el JWT). */
@Data
@AllArgsConstructor
public class AuthResponseDTO {
    private String token;  // JWT generado
    private String tipo;   // "Bearer"
}
