package com.dresshop.api.service;

import com.dresshop.api.dto.ProductoRequest;
import com.dresshop.api.dto.ProductoResponse;
import com.dresshop.api.exception.ApiException;
import com.dresshop.api.exception.ResourceNotFoundException;
import com.dresshop.api.model.Categoria;
import com.dresshop.api.model.Producto;
import com.dresshop.api.repository.CategoriaRepository;
import com.dresshop.api.repository.ProductoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> findAll(Long categoriaId, String search) {
        List<Producto> productos;
        if (search != null && !search.isBlank()) {
            productos = productoRepository.findByNameContainingIgnoreCase(search.trim());
        } else if (categoriaId != null) {
            productos = productoRepository.findByCategoriaId(categoriaId);
        } else {
            productos = productoRepository.findAll(Sort.by("id"));
        }
        return productos.stream().map(ProductoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse findById(Long id) {
        return ProductoResponse.from(buscar(id));
    }

    @Transactional
    public ProductoResponse create(ProductoRequest request) {
        String code = request.code().trim().toUpperCase();
        if (productoRepository.existsByCode(code)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un producto con el código " + code);
        }
        Categoria categoria = buscarCategoria(request.categoriaId());
        Producto producto = new Producto(code, request.name().trim(), request.price(), request.stock(),
                request.criticalStock(), categoria, request.image(), request.description());
        return ProductoResponse.from(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse update(Long id, ProductoRequest request) {
        Producto producto = buscar(id);
        String code = request.code().trim().toUpperCase();
        if (!producto.getCode().equals(code) && productoRepository.existsByCode(code)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un producto con el código " + code);
        }
        producto.setCode(code);
        producto.setName(request.name().trim());
        producto.setPrice(request.price());
        producto.setStock(request.stock());
        producto.setCriticalStock(request.criticalStock());
        producto.setCategoria(buscarCategoria(request.categoriaId()));
        producto.setImage(request.image());
        producto.setDescription(request.description());
        return ProductoResponse.from(productoRepository.save(producto));
    }

    @Transactional
    public void delete(Long id) {
        productoRepository.delete(buscar(id));
    }

    private Producto buscar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto " + id + " no encontrado"));
    }

    private Categoria buscarCategoria(Long categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría " + categoriaId + " no encontrada"));
    }
}