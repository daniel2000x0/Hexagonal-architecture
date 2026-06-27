package com.hexagonal.spring.application.ports.input;

import com.hexagonal.spring.domain.model.RolPago;

import java.util.List;
import java.util.Optional;

public interface RolPagoUseCase {
    List<RolPago> listarTodos();
    Optional<RolPago> buscarPorId(Long id);
    List<RolPago> buscarPorUsuarioId(Long usuarioId);
    RolPago crear(RolPago rolPago);
    RolPago actualizar(Long id, RolPago rolPago);
    void eliminar(Long id);
}
