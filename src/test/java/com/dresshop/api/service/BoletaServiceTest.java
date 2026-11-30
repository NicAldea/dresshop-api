package com.dresshop.api.service;

import com.dresshop.api.dto.BoletaItemRequest;
import com.dresshop.api.dto.BoletaRequest;
import com.dresshop.api.dto.BoletaResponse;
import com.dresshop.api.exception.ApiException;
import com.dresshop.api.exception.ResourceNotFoundException;
import com.dresshop.api.model.Boleta;
import com.dresshop.api.model.Categoria;
import com.dresshop.api.model.Producto;
import com.dresshop.api.model.Role;
import com.dresshop.api.model.Usuario;
import com.dresshop.api.repository.BoletaRepository;
import com.dresshop.api.repository.ProductoRepository;
import com.dresshop.api.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BoletaServiceTest {

    @Mock
    private BoletaRepository boletaRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private BoletaService service;

    private Producto polera;
    private Producto gorro;

    @BeforeEach
    void preparar() {
        Categoria categoria = new Categoria("Ropa Hombre");
        polera = new Producto("POL-001", "Polera Básica", 12990, 25, 5, categoria, null, null);
        gorro = new Producto("GOR-001", "Gorro de Lana", 8990, 1, 1, categoria, null, null);

        Usuario comprador = new Usuario("123456785", "Comprador", "Demo", "comprador@gmail.com", "HASH",
                "Región Metropolitana", "Quilicura", "Calle Demo 123", Role.CLIENTE);
        when(usuarioRepository.findByCorreo("comprador@gmail.com")).thenReturn(Optional.of(comprador));
    }

    private BoletaRequest carrito(BoletaItemRequest... items) {
        return new BoletaRequest(List.of(items));
    }

    @Test
    void comprar_descuentaStockYCalculaElTotal() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(polera));
        when(productoRepository.findById(6L)).thenReturn(Optional.of(gorro));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        BoletaResponse boleta = service.comprar("comprador@gmail.com",
                carrito(new BoletaItemRequest(1L, 3), new BoletaItemRequest(6L, 1)));

        assertEquals(3 * 12990 + 8990, boleta.total());
        assertEquals(22, polera.getStock());
        assertEquals(0, gorro.getStock());
        assertEquals(2, boleta.detalles().size());
    }

    @Test
    void comprar_sinStockSuficiente_lanza409YNoDescuentaNada() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(polera));
        when(productoRepository.findById(6L)).thenReturn(Optional.of(gorro));

        ApiException ex = assertThrows(ApiException.class, () -> service.comprar("comprador@gmail.com",
                carrito(new BoletaItemRequest(1L, 2), new BoletaItemRequest(6L, 5))));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals(25, polera.getStock());
        assertEquals(1, gorro.getStock());
        verify(boletaRepository, never()).save(any());
    }

    @Test
    void comprar_productoRepetidoEnElCarrito_sumaLasCantidades() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(polera));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        BoletaResponse boleta = service.comprar("comprador@gmail.com",
                carrito(new BoletaItemRequest(1L, 2), new BoletaItemRequest(1L, 3)));

        assertEquals(20, polera.getStock());
        assertEquals(1, boleta.detalles().size());
        assertEquals(5, boleta.detalles().get(0).cantidad());
    }

    @Test
    void comprar_conProductoInexistente_lanza404() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.comprar("comprador@gmail.com",
                carrito(new BoletaItemRequest(99L, 1))));
        verify(boletaRepository, never()).save(any());
    }
}