package com.dresshop.api.service;

import com.dresshop.api.dto.CategoriaRequest;
import com.dresshop.api.exception.ApiException;
import com.dresshop.api.model.Categoria;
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
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private CategoriaService service;

    @Test
    void create_conNombreRepetido_lanza409() {
        when(categoriaRepository.existsByNombreIgnoreCase("Calzado")).thenReturn(true);

        ApiException ex = assertThrows(ApiException.class,
                () -> service.create(new CategoriaRequest("Calzado")));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    void delete_conProductosAsociados_lanza409YNoBorra() {
        when(categoriaRepository.findById(3L)).thenReturn(Optional.of(new Categoria("Calzado")));
        when(productoRepository.existsByCategoriaId(3L)).thenReturn(true);

        ApiException ex = assertThrows(ApiException.class, () -> service.delete(3L));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(categoriaRepository, never()).delete(any());
    }

    @Test
    void delete_sinProductos_eliminaLaCategoria() {
        Categoria vacia = new Categoria("Temporada");
        when(categoriaRepository.findById(7L)).thenReturn(Optional.of(vacia));
        when(productoRepository.existsByCategoriaId(7L)).thenReturn(false);

        service.delete(7L);

        verify(categoriaRepository).delete(vacia);
    }
}