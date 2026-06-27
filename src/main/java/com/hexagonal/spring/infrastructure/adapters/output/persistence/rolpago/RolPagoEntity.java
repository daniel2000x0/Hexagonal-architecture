package com.hexagonal.spring.infrastructure.adapters.output.persistence.rolpago;

import com.hexagonal.spring.domain.enums.EstadoRolPago;
import com.hexagonal.spring.infrastructure.adapters.output.persistence.UsuarioEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Entidad JPA que mapea la tabla "roles_pago" (nóminas).
 * Cada rol de pago pertenece a un usuario y contiene múltiples detalles.
 */
@Entity
@Table(name = "roles_pago")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RolPagoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private UsuarioEntity usuario;

    @Column(name = "mes", nullable = false, columnDefinition = "SMALLINT")
    private Integer mes;

    @Column(name = "anio", nullable = false, columnDefinition = "SMALLINT")
    private Integer anio;

    @Column(name = "total_ingresos", precision = 10, scale = 2)
    private BigDecimal totalIngresos;

    @Column(name = "total_egresos", precision = 10, scale = 2)
    private BigDecimal totalEgresos;

    @Column(name = "neto_a_recibir", precision = 10, scale = 2,
            insertable = false, updatable = false)  // Columna calculada por la BD
    private BigDecimal netoARecibir;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDate fechaEmision;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoRolPago estado;

    @OneToMany(mappedBy = "rolPago", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RolPagoDetalleEntity> detalles;
}
