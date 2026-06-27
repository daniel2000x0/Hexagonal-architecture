package com.hexagonal.spring.infrastructure.adapters.output.persistence.rolpago;

import com.hexagonal.spring.domain.enums.TipoDetalleRol;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

/**
 * Entidad JPA que mapea la tabla "rol_pago_detalles".
 * Cada detalle es una línea de ingreso o egreso dentro de una nómina.
 */
@Entity
@Table(name = "rol_pago_detalles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RolPagoDetalleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rol_pago_id", nullable = false)
    private RolPagoEntity rolPago;      // Nómina a la que pertenece

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 20)
    private TipoDetalleRol tipo;        // Ingreso o Egreso

    @Column(name = "concepto", nullable = false, length = 150)
    private String concepto;

    @Column(name = "monto", nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;
}
