package com.hexagonal.spring.infrastructure.adapters.input.rest;

import com.hexagonal.spring.application.ports.input.RolUseCase;
import com.hexagonal.spring.domain.model.Rol;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.RolDTO;
import com.hexagonal.spring.infrastructure.adapters.input.rest.mapper.RolRestMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/roles")
public class RolController {

    private final RolUseCase rolUseCase;
    private final RolRestMapper mapper;

    public RolController(RolUseCase rolUseCase, RolRestMapper mapper) {
        this.rolUseCase = rolUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<List<RolDTO>> listarTodos() {
        List<RolDTO> lista = rolUseCase.listarTodos().stream()
                .map(mapper::toDTO).collect(Collectors.toList());
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RolDTO> buscarPorId(@PathVariable Long id) {
        return rolUseCase.buscarPorId(id)
                .map(r -> ResponseEntity.ok(mapper.toDTO(r)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<RolDTO> crear(@Valid @RequestBody RolDTO dto) {
        Rol domain = mapper.toDomain(dto);
        Rol creado = rolUseCase.crear(domain);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(creado));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RolDTO> actualizar(@PathVariable Long id, @Valid @RequestBody RolDTO dto) {
        Rol domain = mapper.toDomain(dto);
        Rol actualizado = rolUseCase.actualizar(id, domain);
        return ResponseEntity.ok(mapper.toDTO(actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        rolUseCase.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
