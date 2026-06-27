package com.hexagonal.spring.infrastructure.adapters.input.rest.dto;

import com.hexagonal.spring.domain.enums.EstadoRolPago;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolPagoDTO {
    private Long id;
    @NotNull(message = "El ID del usuario es obligatorio")
    private Long usuarioId;
    private String usuarioNombre;
    @NotNull(message = "El mes es obligatorio")
    private Integer mes;
    @NotNull(message = "El año es obligatorio")
    private Integer anio;
    private BigDecimal totalIngresos;
    private BigDecimal totalEgresos;
    private BigDecimal netoARecibir;
    private LocalDate fechaEmision;
    private EstadoRolPago estado;
    private List<RolPagoDetalleDTO> detalles;
}
