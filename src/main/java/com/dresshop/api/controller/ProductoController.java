package com.dresshop.api.controller;

import com.dresshop.api.dto.ProductoRequest;
import com.dresshop.api.dto.ProductoResponse;
import com.dresshop.api.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "CRUD del catálogo de DresShop")
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar productos", description = "Filtros opcionales: categoriaId o search (por nombre)")
    public List<ProductoResponse> getAll(
            @RequestParam(name = "categoriaId", required = false) Long categoriaId,
            @RequestParam(name = "search", required = false) String search) {
        return service.findAll(categoriaId, search);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un producto por id")
    public ProductoResponse getById(@PathVariable("id") Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un producto")
    public ProductoResponse create(@Valid @RequestBody ProductoRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un producto")
    public ProductoResponse update(@PathVariable("id") Long id, @Valid @RequestBody ProductoRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un producto")
    public void delete(@PathVariable("id") Long id) {
        service.delete(id);
    }
}