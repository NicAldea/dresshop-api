package com.dresshop.api.controller;

import com.dresshop.api.dto.BoletaRequest;
import com.dresshop.api.dto.BoletaResponse;
import com.dresshop.api.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/boletas")
@Tag(name = "Boletas", description = "Compra del carrito e historial de compras")
public class BoletaController {

    private final BoletaService boletaService;

    public BoletaController(BoletaService boletaService) {
        this.boletaService = boletaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Comprar el carrito: descuenta stock y genera la boleta (CLIENTE o ADMIN)")
    public BoletaResponse comprar(@Valid @RequestBody BoletaRequest request, Authentication authentication) {
        return boletaService.comprar(authentication.getName(), request);
    }

    @GetMapping("/mis-boletas")
    @Operation(summary = "Historial de compras del usuario con sesión iniciada")
    public List<BoletaResponse> misBoletas(Authentication authentication) {
        return boletaService.misBoletas(authentication.getName());
    }

    @GetMapping
    @Operation(summary = "Listar todas las boletas (ADMIN o VENDEDOR)")
    public List<BoletaResponse> findAll() {
        return boletaService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de una boleta (ADMIN o VENDEDOR)")
    public BoletaResponse findById(@PathVariable("id") Long id) {
        return boletaService.findById(id);
    }
}