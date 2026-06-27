package com.hexagonal.spring.domain.model;

import com.hexagonal.spring.domain.enums.EstadoRolPago;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Modelo de dominio que representa una nómina o rol de pago de un usuario. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolPago {
    private Long id;
    private Usuario usuario;             // Usuario al que pertenece esta nómina
    private Integer mes;                 // Mes de la nómina (1-12)
    private Integer anio;                // Año de la nómina
    private BigDecimal totalIngresos;    // Suma de montos tipo Ingreso
    private BigDecimal totalEgresos;     // Suma de montos tipo Egreso
    @Setter(AccessLevel.NONE)            // Neto calculado por la BD (columna generada)
    private BigDecimal netoARecibir;     // totalIngresos - totalEgresos
    private LocalDate fechaEmision;
    private EstadoRolPago estado;         // Pendiente, Pagado, Anulado
    private List<RolPagoDetalle> detalles; // Líneas de ingreso/egreso
}
