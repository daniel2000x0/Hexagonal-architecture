package com.hexagonal.spring.infrastructure.adapters.input.rest.dto;

import com.hexagonal.spring.domain.enums.EstadoRolPago;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CrearRolPagoDTO {
    @NotNull(message = "El ID del usuario es obligatorio")
    private Long usuarioId;
    @NotNull(message = "El mes es obligatorio")
    private Integer mes;
    @NotNull(message = "El año es obligatorio")
    private Integer anio;
    private LocalDate fechaEmision;
    private EstadoRolPago estado;
    @Valid
    private List<RolPagoDetalleDTO> detalles;
}
