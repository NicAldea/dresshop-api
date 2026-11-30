package com.dresshop.api.controller;

import com.dresshop.api.dto.UsuarioResponse;
import com.dresshop.api.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/me")
    @Operation(summary = "Datos del usuario con sesión iniciada (cualquier rol)")
    public UsuarioResponse me(Authentication authentication) {
        return usuarioService.me(authentication.getName());
    }

    @GetMapping
    @Operation(summary = "Listar todos los usuarios (solo ADMIN)")
    public List<UsuarioResponse> findAll() {
        return usuarioService.findAll();
    }
}