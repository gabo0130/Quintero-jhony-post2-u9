package com.universidad.productosservice.repository;

import com.universidad.productosservice.domain.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class ProductoRepositoryTest {

    @Autowired
    private ProductoRepository productoRepository;

    @BeforeEach
    void setUp() {
        productoRepository.deleteAll();
    }

    @Test
    void save_asignaIdAutomaticamente() {
        Producto guardado = productoRepository
                .save(new Producto(null, "Laptop", 1500.0, 10));

        assertNotNull(guardado.getId());
        assertTrue(guardado.getId() > 0);
    }

    @Test
    void findById_existente_retornaProducto() {
        Producto guardado = productoRepository
                .save(new Producto(null, "Mouse", 50.0, 100));

        Optional<Producto> resultado =
                productoRepository.findById(guardado.getId());

        assertTrue(resultado.isPresent());
        assertEquals("Mouse", resultado.get().getNombre());
        assertEquals(50.0, resultado.get().getPrecio());
    }

    @Test
    void findById_noExistente_retornaVacio() {
        Optional<Producto> resultado = productoRepository.findById(999L);

        assertFalse(resultado.isPresent());
    }

    @Test
    void findAll_retornaListaCompleta() {
        productoRepository.save(new Producto(null, "Teclado", 80.0, 50));
        productoRepository.save(new Producto(null, "Monitor", 350.0, 20));

        List<Producto> productos = productoRepository.findAll();

        assertEquals(2, productos.size());
    }

    @Test
    void findAll_bdVacia_retornaListaVacia() {
        List<Producto> productos = productoRepository.findAll();

        assertTrue(productos.isEmpty());
    }

    @Test
    void deleteById_eliminaProducto() {
        Producto guardado = productoRepository
                .save(new Producto(null, "Webcam", 90.0, 15));

        productoRepository.deleteById(guardado.getId());

        assertFalse(productoRepository.findById(guardado.getId()).isPresent());
    }

    @Test
    void save_actualizaProductoExistente() {
        Producto guardado = productoRepository
                .save(new Producto(null, "Auriculares", 120.0, 30));

        guardado.setPrecio(99.0);
        guardado.setStock(25);
        Producto actualizado = productoRepository.save(guardado);

        assertEquals(guardado.getId(), actualizado.getId());
        assertEquals(99.0, actualizado.getPrecio());
        assertEquals(25, actualizado.getStock());
    }
}
