package com.hexagonal.spring.application.services;

import com.hexagonal.spring.application.ports.input.RolPagoUseCase;
import com.hexagonal.spring.application.ports.output.RolPagoRepositoryPort;
import com.hexagonal.spring.domain.exception.RolPagoNoEncontradoException;
import com.hexagonal.spring.domain.model.RolPago;

import java.util.List;
import java.util.Optional;

public class RolPagoService implements RolPagoUseCase {

    private final RolPagoRepositoryPort rolPagoRepository;

    public RolPagoService(RolPagoRepositoryPort rolPagoRepository) {
        this.rolPagoRepository = rolPagoRepository;
    }

    @Override
    public List<RolPago> listarTodos() {
        return rolPagoRepository.listarTodos();
    }

    @Override
    public Optional<RolPago> buscarPorId(Long id) {
        return rolPagoRepository.buscarPorId(id);
    }

    @Override
    public List<RolPago> buscarPorUsuarioId(Long usuarioId) {
        return rolPagoRepository.buscarPorUsuarioId(usuarioId);
    }

    @Override
    public RolPago crear(RolPago rolPago) {
        return rolPagoRepository.guardar(rolPago);
    }

    @Override
    public RolPago actualizar(Long id, RolPago rolPago) {
        RolPago existente = rolPagoRepository.buscarPorId(id)
                .orElseThrow(() -> new RolPagoNoEncontradoException("Nómina no encontrada con id: " + id));
        existente.setMes(rolPago.getMes());
        existente.setAnio(rolPago.getAnio());
        existente.setTotalIngresos(rolPago.getTotalIngresos());
        existente.setTotalEgresos(rolPago.getTotalEgresos());
        existente.setFechaEmision(rolPago.getFechaEmision());
        existente.setEstado(rolPago.getEstado());
        existente.setUsuario(rolPago.getUsuario());
        return rolPagoRepository.guardar(existente);
    }

    @Override
    public void eliminar(Long id) {
        if (rolPagoRepository.buscarPorId(id).isEmpty()) {
            throw new RolPagoNoEncontradoException("Nómina no encontrada con id: " + id);
        }
        rolPagoRepository.eliminar(id);
    }
}
