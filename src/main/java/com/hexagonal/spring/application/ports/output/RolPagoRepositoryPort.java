package com.hexagonal.spring.application.ports.output;

import com.hexagonal.spring.domain.model.RolPago;

import java.util.List;
import java.util.Optional;

public interface RolPagoRepositoryPort {
    List<RolPago> listarTodos();
    Optional<RolPago> buscarPorId(Long id);
    List<RolPago> buscarPorUsuarioId(Long usuarioId);
    RolPago guardar(RolPago rolPago);
    void eliminar(Long id);
}
