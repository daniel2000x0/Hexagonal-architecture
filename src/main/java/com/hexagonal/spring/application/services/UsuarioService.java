package com.hexagonal.spring.application.services;

import com.hexagonal.spring.application.ports.input.ActualizarUsuarioUseCase;
import com.hexagonal.spring.application.ports.input.BuscarUsuarioUseCase;
import com.hexagonal.spring.application.ports.input.CrearUsuarioUseCase;
import com.hexagonal.spring.application.ports.output.EmailSenderPort;
import com.hexagonal.spring.application.ports.output.UsuarioRepositoryPort;
import com.hexagonal.spring.domain.exception.CorreoDuplicadoException;
import com.hexagonal.spring.domain.exception.UsuarioNoEncontradoException;
import com.hexagonal.spring.domain.model.Usuario;
import java.util.List;
import java.util.Optional;

public class UsuarioService implements CrearUsuarioUseCase, BuscarUsuarioUseCase, ActualizarUsuarioUseCase {

    private final UsuarioRepositoryPort usuarioRepository;
    private final EmailSenderPort emailSender;

    public UsuarioService(UsuarioRepositoryPort usuarioRepository, EmailSenderPort emailSender) {
        this.usuarioRepository = usuarioRepository;
        this.emailSender = emailSender;
    }

    @Override
    public Usuario crear(Usuario usuario) {
        if (usuarioRepository.buscarPorCorreo(usuario.getCorreo()).isPresent()) {
            throw new CorreoDuplicadoException("El correo " + usuario.getCorreo() + " ya está registrado");
        }
        Usuario creado = usuarioRepository.guardar(usuario);
        emailSender.enviarBienvenida(creado);
        return creado;
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.buscarPorId(id);
    }

    @Override
    public Optional<Usuario> buscarPorCorreo(String correo) {
        return usuarioRepository.buscarPorCorreo(correo);
    }

    @Override
    public List<Usuario> listarTodos() {
        return usuarioRepository.listarTodos();
    }

    @Override
    public Usuario actualizar(Long id, Usuario usuario) {
        Usuario existente = usuarioRepository.buscarPorId(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException("Usuario no encontrado con id: " + id));
        if (!existente.getCorreo().equals(usuario.getCorreo()) &&
                usuarioRepository.buscarPorCorreo(usuario.getCorreo()).isPresent()) {
            throw new CorreoDuplicadoException("El correo " + usuario.getCorreo() + " ya está en uso");
        }
        existente.setNombre(usuario.getNombre());
        existente.setCorreo(usuario.getCorreo());
        if (usuario.getContrasena() != null && !usuario.getContrasena().isBlank()) {
            existente.setContrasena(usuario.getContrasena());
        }
        existente.setActivo(usuario.isActivo());
        if (usuario.getRoles() != null) {
            existente.setRoles(usuario.getRoles());
        }
        return usuarioRepository.guardar(existente);
    }

    @Override
    public void eliminar(Long id) {
        if (usuarioRepository.buscarPorId(id).isEmpty()) {
            throw new UsuarioNoEncontradoException("Usuario no encontrado con id: " + id);
        }
        usuarioRepository.eliminar(id);
    }
}
