package com.hexagonal.spring.infrastructure.adapters.input.rest.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolDTO {
    private Long id;
    @NotBlank(message = "El nombre del rol es obligatorio")
    private String nombreRol;
    private String descripcion;
}
