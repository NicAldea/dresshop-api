package com.dresshop.api.service;

import com.dresshop.api.dto.BoletaItemRequest;
import com.dresshop.api.dto.BoletaRequest;
import com.dresshop.api.dto.BoletaResponse;
import com.dresshop.api.exception.ApiException;
import com.dresshop.api.exception.ResourceNotFoundException;
import com.dresshop.api.model.Boleta;
import com.dresshop.api.model.DetalleBoleta;
import com.dresshop.api.model.Producto;
import com.dresshop.api.model.Usuario;
import com.dresshop.api.repository.BoletaRepository;
import com.dresshop.api.repository.ProductoRepository;
import com.dresshop.api.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class BoletaService {

    private final BoletaRepository boletaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public BoletaService(BoletaRepository boletaRepository, ProductoRepository productoRepository,
                         UsuarioRepository usuarioRepository) {
        this.boletaRepository = boletaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public BoletaResponse comprar(String correo, BoletaRequest request) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        // 1) Agrupar: si el mismo producto viene en dos líneas, se suman las cantidades
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (BoletaItemRequest item : request.items()) {
            cantidades.merge(item.productoId(), item.cantidad(), Integer::sum);
        }

        // 2) Validar TODO el carrito antes de tocar el stock
        Map<Producto, Integer> aComprar = new LinkedHashMap<>();
        for (Map.Entry<Long, Integer> linea : cantidades.entrySet()) {
            Producto producto = productoRepository.findById(linea.getKey())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto " + linea.getKey() + " no encontrado"));
            if (producto.getStock() < linea.getValue()) {
                throw new ApiException(HttpStatus.CONFLICT,
                        "Stock insuficiente de " + producto.getName() + ": quedan " + producto.getStock());
            }
            aComprar.put(producto, linea.getValue());
        }

        // 3) Recién ahora: descontar stock y armar la boleta con sus detalles
        Boleta boleta = new Boleta(usuario, LocalDateTime.now());
        aComprar.forEach((producto, cantidad) -> {
            producto.setStock(producto.getStock() - cantidad);
            boleta.agregarDetalle(new DetalleBoleta(producto, cantidad));
        });

        return BoletaResponse.from(boletaRepository.save(boleta));
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> misBoletas(String correo) {
        return boletaRepository.findByUsuarioCorreoOrderByFechaDesc(correo).stream()
                .map(BoletaResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> findAll() {
        return boletaRepository.findAllByOrderByFechaDesc().stream()
                .map(BoletaResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BoletaResponse findById(Long id) {
        return boletaRepository.findById(id)
                .map(BoletaResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Boleta " + id + " no encontrada"));
    }
}