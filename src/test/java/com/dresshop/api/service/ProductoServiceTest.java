package com.dresshop.api.service;

import com.dresshop.api.dto.ProductoRequest;
import com.dresshop.api.dto.ProductoResponse;
import com.dresshop.api.exception.ApiException;
import com.dresshop.api.exception.ResourceNotFoundException;
import com.dresshop.api.model.Categoria;
import com.dresshop.api.model.Producto;
import com.dresshop.api.repository.CategoriaRepository;
import com.dresshop.api.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ProductoService service;

    private final Categoria ropaHombre = new Categoria("Ropa Hombre");

    private ProductoRequest request(String code, int stock) {
        return new ProductoRequest(code, "Polera Oversize", 15990, stock, 3, 1L, "/img/polera.jpg", "Polera de prueba");
    }

    @Test
    void findById_inexistente_lanza404() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void create_guardaElCodigoEnMayusculasYDevuelveLaCategoria() {
        when(productoRepository.existsByCode("POL-002")).thenReturn(false);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(ropaHombre));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductoResponse resultado = service.create(request(" pol-002 ", 10));

        assertEquals("POL-002", resultado.code());
        assertEquals("Ropa Hombre", resultado.category());
        verify(productoRepository).save(any(Producto.class));
    }

    @Test
    void create_conCodigoDuplicado_lanza409YNoGuarda() {
        when(productoRepository.existsByCode("POL-001")).thenReturn(true);

        ApiException ex = assertThrows(ApiException.class, () -> service.create(request("POL-001", 10)));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(productoRepository, never()).save(any());
    }

    @Test
    void create_conCategoriaInexistente_lanza404() {
        when(productoRepository.existsByCode("POL-002")).thenReturn(false);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.create(request("POL-002", 10)));
        verify(productoRepository, never()).save(any());
    }

    @Test
    void update_cambiaElPrecio() {
        Producto existente = new Producto("POL-002", "Polera Oversize", 15990, 10, 3, ropaHombre, null, null);
        when(productoRepository.findById(5L)).thenReturn(Optional.of(existente));
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(ropaHombre));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductoRequest cambio = new ProductoRequest("POL-002", "Polera Oversize", 13990, 10, 3, 1L, null, null);
        ProductoResponse resultado = service.update(5L, cambio);

        assertEquals(13990, resultado.price());
    }

    @Test
    void stockCritico_esVerdaderoCuandoElStockLlegaAlMinimo() {
        Producto pocoStock = new Producto("GOR-001", "Gorro", 8990, 3, 3, ropaHombre, null, null);
        Producto conStock = new Producto("GOR-002", "Gorro", 8990, 20, 3, ropaHombre, null, null);

        assertTrue(ProductoResponse.from(pocoStock).stockCritico());
        assertFalse(ProductoResponse.from(conStock).stockCritico());
    }
}