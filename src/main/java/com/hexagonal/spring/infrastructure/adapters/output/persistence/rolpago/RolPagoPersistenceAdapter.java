package com.hexagonal.spring.infrastructure.adapters.output.persistence.rolpago;

import com.hexagonal.spring.application.ports.output.RolPagoRepositoryPort;
import com.hexagonal.spring.domain.model.RolPago;
import com.hexagonal.spring.domain.model.RolPagoDetalle;
import com.hexagonal.spring.domain.model.Usuario;
import com.hexagonal.spring.infrastructure.adapters.output.persistence.UsuarioEntity;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class RolPagoPersistenceAdapter implements RolPagoRepositoryPort {

    private final RolPagoJpaRepository repository;

    public RolPagoPersistenceAdapter(RolPagoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<RolPago> listarTodos() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<RolPago> buscarPorId(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<RolPago> buscarPorUsuarioId(Long usuarioId) {
        return repository.findByUsuarioId(usuarioId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public RolPago guardar(RolPago rolPago) {
        RolPagoEntity entity = toEntity(rolPago);
        RolPagoEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public void eliminar(Long id) {
        repository.deleteById(id);
    }

    private RolPagoEntity toEntity(RolPago domain) {
        if (domain.getId() != null) {
            RolPagoEntity existente = repository.findById(domain.getId()).orElse(null);
            if (existente != null) {
                existente.setMes(domain.getMes());
                existente.setAnio(domain.getAnio());
                existente.setTotalIngresos(domain.getTotalIngresos());
                existente.setTotalEgresos(domain.getTotalEgresos());
                existente.setFechaEmision(domain.getFechaEmision());
                existente.setEstado(domain.getEstado());
                if (domain.getUsuario() != null) {
                    UsuarioEntity ue = new UsuarioEntity();
                    ue.setId(domain.getUsuario().getId());
                    existente.setUsuario(ue);
                }
                if (domain.getDetalles() != null) {
                    existente.getDetalles().clear();
                    for (RolPagoDetalle det : domain.getDetalles()) {
                        RolPagoDetalleEntity de = new RolPagoDetalleEntity();
                        de.setTipo(det.getTipo());
                        de.setConcepto(det.getConcepto());
                        de.setMonto(det.getMonto());
                        de.setRolPago(existente);
                        existente.getDetalles().add(de);
                    }
                }
                return existente;
            }
        }
        RolPagoEntity entity = new RolPagoEntity();
        if (domain.getUsuario() != null) {
            UsuarioEntity ue = new UsuarioEntity();
            ue.setId(domain.getUsuario().getId());
            entity.setUsuario(ue);
        }
        entity.setMes(domain.getMes());
        entity.setAnio(domain.getAnio());
        entity.setTotalIngresos(domain.getTotalIngresos());
        entity.setTotalEgresos(domain.getTotalEgresos());
        entity.setFechaEmision(domain.getFechaEmision());
        entity.setEstado(domain.getEstado());
        if (domain.getDetalles() != null) {
            entity.setDetalles(domain.getDetalles().stream().map(det -> {
                RolPagoDetalleEntity de = new RolPagoDetalleEntity();
                de.setTipo(det.getTipo());
                de.setConcepto(det.getConcepto());
                de.setMonto(det.getMonto());
                de.setRolPago(entity);
                return de;
            }).collect(Collectors.toList()));
        }
        return entity;
    }

    private RolPago toDomain(RolPagoEntity entity) {
        RolPago domain = new RolPago();
        domain.setId(entity.getId());
        domain.setMes(entity.getMes());
        domain.setAnio(entity.getAnio());
        domain.setTotalIngresos(entity.getTotalIngresos());
        domain.setTotalEgresos(entity.getTotalEgresos());
        domain.setFechaEmision(entity.getFechaEmision());
        domain.setEstado(entity.getEstado());
        if (entity.getUsuario() != null) {
            Usuario u = new Usuario();
            u.setId(entity.getUsuario().getId());
            u.setNombre(entity.getUsuario().getNombre());
            u.setCorreo(entity.getUsuario().getCorreo());
            domain.setUsuario(u);
        }
        if (entity.getDetalles() != null) {
            domain.setDetalles(entity.getDetalles().stream().map(det -> {
                RolPagoDetalle dd = new RolPagoDetalle();
                dd.setId(det.getId());
                dd.setTipo(det.getTipo());
                dd.setConcepto(det.getConcepto());
                dd.setMonto(det.getMonto());
                return dd;
            }).collect(Collectors.toList()));
        }
        return domain;
    }
}
