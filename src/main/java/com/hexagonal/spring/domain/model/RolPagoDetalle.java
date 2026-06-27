package com.hexagonal.spring.domain.model;

import com.hexagonal.spring.domain.enums.TipoDetalleRol;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/** Modelo de dominio que representa una línea individual dentro de una nómina. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolPagoDetalle {
    private Long id;
    private TipoDetalleRol tipo;    // Ingreso o Egreso
    private String concepto;        // Descripción del concepto
    private BigDecimal monto;       // Valor monetario
}
