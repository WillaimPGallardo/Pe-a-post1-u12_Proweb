package com.udes.productos;

import com.udes.productos.exception.ProductoNotFoundException;
import com.udes.productos.model.Producto;
import com.udes.productos.repository.ProductoRepository;
import com.udes.productos.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository repository;

    @InjectMocks
    private ProductoService service;

    @Test
    void listarTodos_retornaListaDeProductos() {
        Producto p1 = new Producto("Test1", new BigDecimal("100.00"), 5, "Cat1");
        Producto p2 = new Producto("Test2", new BigDecimal("200.00"), 3, "Cat2");
        when(repository.findAll()).thenReturn(Arrays.asList(p1, p2));

        List<Producto> resultado = service.listarTodos();

        assertEquals(2, resultado.size());
        verify(repository).findAll();
    }

    @Test
    void buscarPorId_existente_retornaProducto() {
        Producto p = new Producto("Laptop", new BigDecimal("4500000.00"), 10, "Electronica");
        p.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(p));

        Producto resultado = service.buscarPorId(1L);

        assertNotNull(resultado);
        assertEquals("Laptop", resultado.getNombre());
    }

    @Test
    void buscarPorId_noExistente_lanzaExcepcion() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProductoNotFoundException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void crear_guardaProducto() {
        Producto nuevo = new Producto("Nuevo", new BigDecimal("500.00"), 7, "Cat");
        when(repository.save(nuevo)).thenReturn(nuevo);

        Producto resultado = service.crear(nuevo);

        assertEquals("Nuevo", resultado.getNombre());
        verify(repository).save(nuevo);
    }
}
