package com.hexagonal.spring.infrastructure.adapters.input.rest.mapper;

import com.hexagonal.spring.domain.model.RolPago;
import com.hexagonal.spring.domain.model.RolPagoDetalle;
import com.hexagonal.spring.domain.model.Usuario;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.CrearRolPagoDTO;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.RolPagoDTO;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.RolPagoDetalleDTO;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class RolPagoRestMapper {

    public RolPagoDTO toDTO(RolPago domain) {
        List<RolPagoDetalleDTO> detalleDTOs = domain.getDetalles() != null
                ? domain.getDetalles().stream().map(this::toDetalleDTO).collect(Collectors.toList())
                : Collections.emptyList();
        return new RolPagoDTO(
                domain.getId(),
                domain.getUsuario() != null ? domain.getUsuario().getId() : null,
                domain.getUsuario() != null ? domain.getUsuario().getNombre() : null,
                domain.getMes(),
                domain.getAnio(),
                domain.getTotalIngresos(),
                domain.getTotalEgresos(),
                domain.getNetoARecibir(),
                domain.getFechaEmision(),
                domain.getEstado(),
                detalleDTOs
        );
    }

    public RolPagoDetalleDTO toDetalleDTO(RolPagoDetalle domain) {
        return new RolPagoDetalleDTO(domain.getId(), domain.getTipo(), domain.getConcepto(), domain.getMonto());
    }

    public RolPago toDomain(CrearRolPagoDTO dto, Usuario usuario) {
        RolPago rolPago = new RolPago();
        rolPago.setUsuario(usuario);
        rolPago.setMes(dto.getMes());
        rolPago.setAnio(dto.getAnio());
        rolPago.setFechaEmision(dto.getFechaEmision() != null ? dto.getFechaEmision() : LocalDate.now());
        rolPago.setEstado(dto.getEstado() != null ? dto.getEstado() : com.hexagonal.spring.domain.enums.EstadoRolPago.Pendiente);
        rolPago.setTotalIngresos(BigDecimal.ZERO);
        rolPago.setTotalEgresos(BigDecimal.ZERO);

        if (dto.getDetalles() != null) {
            List<RolPagoDetalle> detalles = dto.getDetalles().stream().map(det -> {
                RolPagoDetalle rpd = new RolPagoDetalle();
                rpd.setTipo(det.getTipo());
                rpd.setConcepto(det.getConcepto());
                rpd.setMonto(det.getMonto());
                return rpd;
            }).collect(Collectors.toList());
            rolPago.setDetalles(detalles);
            recalcularTotales(rolPago);
        }

        return rolPago;
    }

    private void recalcularTotales(RolPago rp) {
        BigDecimal ingresos = rp.getDetalles().stream()
                .filter(d -> d.getTipo() == com.hexagonal.spring.domain.enums.TipoDetalleRol.Ingreso)
                .map(RolPagoDetalle::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal egresos = rp.getDetalles().stream()
                .filter(d -> d.getTipo() == com.hexagonal.spring.domain.enums.TipoDetalleRol.Egreso)
                .map(RolPagoDetalle::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        rp.setTotalIngresos(ingresos);
        rp.setTotalEgresos(egresos);
    }
}
