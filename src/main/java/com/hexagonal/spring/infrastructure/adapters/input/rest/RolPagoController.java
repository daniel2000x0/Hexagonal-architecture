package com.hexagonal.spring.infrastructure.adapters.input.rest;

import com.hexagonal.spring.application.ports.input.RolPagoUseCase;
import com.hexagonal.spring.application.ports.input.BuscarUsuarioUseCase;
import com.hexagonal.spring.domain.exception.UsuarioNoEncontradoException;
import com.hexagonal.spring.domain.model.RolPago;
import com.hexagonal.spring.domain.model.Usuario;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.CrearRolPagoDTO;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.RolPagoDTO;
import com.hexagonal.spring.infrastructure.adapters.input.rest.mapper.RolPagoRestMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/nominas")
public class RolPagoController {

    private final RolPagoUseCase rolPagoUseCase;
    private final BuscarUsuarioUseCase buscarUsuarioUseCase;
    private final RolPagoRestMapper mapper;

    public RolPagoController(RolPagoUseCase rolPagoUseCase,
                             BuscarUsuarioUseCase buscarUsuarioUseCase,
                             RolPagoRestMapper mapper) {
        this.rolPagoUseCase = rolPagoUseCase;
        this.buscarUsuarioUseCase = buscarUsuarioUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<List<RolPagoDTO>> listarTodas() {
        List<RolPagoDTO> lista = rolPagoUseCase.listarTodos().stream()
                .map(mapper::toDTO).collect(Collectors.toList());
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RolPagoDTO> buscarPorId(@PathVariable Long id) {
        return rolPagoUseCase.buscarPorId(id)
                .map(r -> ResponseEntity.ok(mapper.toDTO(r)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<RolPagoDTO>> buscarPorUsuarioId(@PathVariable Long usuarioId) {
        List<RolPagoDTO> lista = rolPagoUseCase.buscarPorUsuarioId(usuarioId).stream()
                .map(mapper::toDTO).collect(Collectors.toList());
        return ResponseEntity.ok(lista);
    }

    @PostMapping
    public ResponseEntity<RolPagoDTO> crear(@Valid @RequestBody CrearRolPagoDTO dto) {
        Usuario usuario = buscarUsuarioUseCase.buscarPorId(dto.getUsuarioId())
                .orElseThrow(() -> new UsuarioNoEncontradoException("Usuario no encontrado con id: " + dto.getUsuarioId()));
        RolPago domain = mapper.toDomain(dto, usuario);
        RolPago creado = rolPagoUseCase.crear(domain);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(creado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        rolPagoUseCase.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
