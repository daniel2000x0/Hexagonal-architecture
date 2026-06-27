package com.hexagonal.spring.infrastructure.config.seeder;

import com.hexagonal.spring.domain.enums.EstadoRolPago;
import com.hexagonal.spring.domain.enums.TipoDetalleRol;
import com.hexagonal.spring.infrastructure.adapters.output.persistence.RolEntity;
import com.hexagonal.spring.infrastructure.adapters.output.persistence.RolJpaRepository;
import com.hexagonal.spring.infrastructure.adapters.output.persistence.UsuarioEntity;
import com.hexagonal.spring.infrastructure.adapters.output.persistence.UsuarioJpaRepository;
import com.hexagonal.spring.infrastructure.adapters.output.persistence.rolpago.RolPagoDetalleEntity;
import com.hexagonal.spring.infrastructure.adapters.output.persistence.rolpago.RolPagoEntity;
import com.hexagonal.spring.infrastructure.adapters.output.persistence.rolpago.RolPagoJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Poblador inicial de la BD (data seeder).
 * Se ejecuta al arrancar la aplicación si las tablas están vacías.
 * Crea roles por defecto, un usuario admin, y datos demo de nóminas.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final RolJpaRepository rolRepo;
    private final UsuarioJpaRepository usuarioRepo;
    private final RolPagoJpaRepository rolPagoRepo;
    private final BCryptPasswordEncoder encoder;

    public DataSeeder(RolJpaRepository rolRepo, UsuarioJpaRepository usuarioRepo,
                      RolPagoJpaRepository rolPagoRepo) {
        this.rolRepo = rolRepo;
        this.usuarioRepo = usuarioRepo;
        this.rolPagoRepo = rolPagoRepo;
        this.encoder = new BCryptPasswordEncoder();
    }

    @Override
    public void run(String... args) {
        // Solo poblar si no hay datos
        if (rolRepo.count() > 0) {
            log.info("BD ya poblada — seeder omitido");
            return;
        }

        log.info("=== INICIO POBLACIÓN DE DATOS ===");

        // 1. Crear roles
        RolEntity rolAdmin = crearRol("ADMIN", "Acceso total al sistema");
        RolEntity rolUser  = crearRol("USER",  "Acceso básico de usuario");
        RolEntity rolRH    = crearRol("RH",    "Acceso a módulo de nóminas");

        // 2. Crear usuario admin
        UsuarioEntity admin = crearUsuario(
                "Admin Sistema",
                "admin@hexagonal.com",
                "admin123",
                true,
                Set.of(rolAdmin, rolUser)
        );

        // 3. Crear usuario regular
        UsuarioEntity user = crearUsuario(
                "Juan Pérez",
                "juan@example.com",
                "123456",
                true,
                Set.of(rolUser)
        );

        // 4. Crear datos demo de nóminas
        crearRolPagoConDetalles(user, 6, 2026,
                List.of(
                        new Object[]{"Sueldo base",       new BigDecimal("2500.00"), TipoDetalleRol.Ingreso},
                        new Object[]{"Bono productividad", new BigDecimal("500.00"),  TipoDetalleRol.Ingreso},
                        new Object[]{"Horas extra",        new BigDecimal("300.00"),  TipoDetalleRol.Ingreso},
                        new Object[]{"Impuesto renta",     new BigDecimal("-350.00"), TipoDetalleRol.Egreso},
                        new Object[]{"Seguro social",      new BigDecimal("-150.00"), TipoDetalleRol.Egreso},
                        new Object[]{"Préstamo",           new BigDecimal("-200.00"), TipoDetalleRol.Egreso}
                ),
                EstadoRolPago.Pendiente
        );

        crearRolPagoConDetalles(user, 5, 2026,
                List.of(
                        new Object[]{"Sueldo base",       new BigDecimal("2500.00"), TipoDetalleRol.Ingreso},
                        new Object[]{"Bono antigüedad",   new BigDecimal("200.00"),  TipoDetalleRol.Ingreso},
                        new Object[]{"Impuesto renta",     new BigDecimal("-320.00"), TipoDetalleRol.Egreso},
                        new Object[]{"Seguro social",      new BigDecimal("-150.00"), TipoDetalleRol.Egreso}
                ),
                EstadoRolPago.Pagado
        );

        log.info("=== POBLACIÓN COMPLETADA ===");
        log.info("  Roles: {} creados", rolRepo.count());
        log.info("  Usuarios: {} creados", usuarioRepo.count());
        log.info("  Nóminas: {} creadas", rolPagoRepo.count());
    }

    private RolEntity crearRol(String nombre, String descripcion) {
        RolEntity rol = new RolEntity(null, nombre, descripcion, LocalDateTime.now());
        return rolRepo.save(rol);
    }

    private UsuarioEntity crearUsuario(String nombre, String correo,
                                       String contrasena, boolean activo,
                                       Set<RolEntity> roles) {
        UsuarioEntity u = new UsuarioEntity(
                null, nombre, correo,
                encoder.encode(contrasena),
                activo, LocalDateTime.now(),
                roles
        );
        return usuarioRepo.save(u);
    }

    @SuppressWarnings("unchecked")
    private void crearRolPagoConDetalles(UsuarioEntity usuario, int mes, int anio,
                                          List<Object[]> detalleData,
                                          EstadoRolPago estado) {
        BigDecimal totalIngresos = BigDecimal.ZERO;
        BigDecimal totalEgresos = BigDecimal.ZERO;

        for (Object[] d : detalleData) {
            BigDecimal monto = (BigDecimal) d[1];
            TipoDetalleRol tipo = (TipoDetalleRol) d[2];
            if (tipo == TipoDetalleRol.Ingreso) {
                totalIngresos = totalIngresos.add(monto);
            } else {
                totalEgresos = totalEgresos.add(monto.abs());
            }
        }

        RolPagoEntity nomina = new RolPagoEntity(
                null, usuario, mes, anio,
                totalIngresos, totalEgresos, null,
                LocalDate.of(anio, mes, 15), estado,
                new java.util.ArrayList<>()
        );
        nomina = rolPagoRepo.save(nomina);

        for (Object[] d : detalleData) {
            String concepto = (String) d[0];
            BigDecimal monto = (BigDecimal) d[1];
            TipoDetalleRol tipo = (TipoDetalleRol) d[2];
            RolPagoDetalleEntity det = new RolPagoDetalleEntity(
                    null, nomina, tipo, concepto, monto.abs()
            );
            nomina.getDetalles().add(det);
        }
        rolPagoRepo.save(nomina);
    }
}
