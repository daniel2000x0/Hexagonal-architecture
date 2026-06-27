package com.hexagonal.spring.infrastructure.adapters.input.rest;

import com.hexagonal.spring.application.ports.input.ActualizarUsuarioUseCase;
import com.hexagonal.spring.application.ports.input.BuscarUsuarioUseCase;
import com.hexagonal.spring.application.ports.input.CrearUsuarioUseCase;
import com.hexagonal.spring.domain.model.Usuario;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.ActualizarUsuarioDTO;
import com.hexagonal.spring.infrastructure.adapters.input.rest.dto.UsuarioDTO;
import com.hexagonal.spring.infrastructure.adapters.input.rest.mapper.UsuarioRestMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final CrearUsuarioUseCase crearUsuarioUseCase;
    private final BuscarUsuarioUseCase buscarUsuarioUseCase;
    private final ActualizarUsuarioUseCase actualizarUsuarioUseCase;
    private final UsuarioRestMapper mapper;

    public UsuarioController(CrearUsuarioUseCase crearUsuarioUseCase,
                              BuscarUsuarioUseCase buscarUsuarioUseCase,
                              ActualizarUsuarioUseCase actualizarUsuarioUseCase,
                              UsuarioRestMapper mapper) {
        this.crearUsuarioUseCase = crearUsuarioUseCase;
        this.buscarUsuarioUseCase = buscarUsuarioUseCase;
        this.actualizarUsuarioUseCase = actualizarUsuarioUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> listarTodos() {
        List<UsuarioDTO> lista = buscarUsuarioUseCase.listarTodos().stream()
                .map(mapper::toDTO).collect(Collectors.toList());
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDTO> buscarPorId(@PathVariable Long id) {
        return buscarUsuarioUseCase.buscarPorId(id)
                .map(mapper::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<UsuarioDTO> crear(@Valid @RequestBody UsuarioDTO dto) {
        Usuario domain = mapper.toDomain(dto);
        Usuario creado = crearUsuarioUseCase.crear(domain);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(creado));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioDTO> actualizar(@PathVariable Long id, @Valid @RequestBody ActualizarUsuarioDTO dto) {
        Usuario domain = mapper.toDomain(id, dto);
        Usuario actualizado = actualizarUsuarioUseCase.actualizar(id, domain);
        return ResponseEntity.ok(mapper.toDTO(actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        actualizarUsuarioUseCase.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
