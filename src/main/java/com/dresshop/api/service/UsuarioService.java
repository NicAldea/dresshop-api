package com.dresshop.api.service;

import com.dresshop.api.dto.UsuarioResponse;
import com.dresshop.api.exception.ResourceNotFoundException;
import com.dresshop.api.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public UsuarioResponse me(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .map(UsuarioResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> findAll() {
        return usuarioRepository.findAll(Sort.by("id")).stream()
                .map(UsuarioResponse::from)
                .toList();
    }
}