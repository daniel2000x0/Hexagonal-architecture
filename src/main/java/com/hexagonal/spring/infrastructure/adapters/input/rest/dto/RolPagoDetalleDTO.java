package com.hexagonal.spring.infrastructure.adapters.input.rest.dto;

import com.hexagonal.spring.domain.enums.TipoDetalleRol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolPagoDetalleDTO {
    private Long id;
    @NotNull(message = "El tipo es obligatorio")
    private TipoDetalleRol tipo;
    @NotBlank(message = "El concepto es obligatorio")
    private String concepto;
    @NotNull(message = "El monto es obligatorio")
    private BigDecimal monto;
}
