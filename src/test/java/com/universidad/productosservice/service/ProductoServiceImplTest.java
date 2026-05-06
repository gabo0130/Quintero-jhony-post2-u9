package com.universidad.productosservice.service;

import com.universidad.productosservice.domain.Producto;
import com.universidad.productosservice.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceImplTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    @Captor
    private ArgumentCaptor<Producto> productoCaptor;

    // =========================================================
    // Paso 3: Pruebas del caso exitoso (Happy Path)
    // =========================================================

    @Test
    void crear_datosValidos_retornaProductoGuardado() {
        // Arrange
        Producto guardado = new Producto(1L, "Laptop", 1500.0, 10);
        when(productoRepository.save(any(Producto.class))).thenReturn(guardado);

        // Act
        Producto resultado = productoService.crear("Laptop", 1500.0, 10);

        // Assert
        assertNotNull(resultado.getId());
        assertEquals("Laptop", resultado.getNombre());
        assertEquals(1500.0, resultado.getPrecio());
        assertEquals(10, resultado.getStock());
        verify(productoRepository, times(1)).save(any(Producto.class));
    }

    @Test
    void buscarPorId_existente_retornaProducto() {
        // Arrange
        Producto producto = new Producto(1L, "Mouse", 50.0, 100);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        // Act
        Producto resultado = productoService.buscarPorId(1L);

        // Assert
        assertEquals("Mouse", resultado.getNombre());
        assertEquals(50.0, resultado.getPrecio());
        assertEquals(100, resultado.getStock());
    }

    @Test
    void actualizarStock_stockValido_retornaProductoActualizado() {
        // Arrange
        Producto producto = new Producto(1L, "Teclado", 80.0, 20);
        Producto actualizado = new Producto(1L, "Teclado", 80.0, 50);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenReturn(actualizado);

        // Act
        Producto resultado = productoService.actualizarStock(1L, 50);

        // Assert
        assertEquals(50, resultado.getStock());
        verify(productoRepository, times(1)).save(any(Producto.class));
    }

    @Test
    void listarTodos_retornaListaDeProductos() {
        // Arrange
        when(productoRepository.findAll()).thenReturn(java.util.List.of(
                new Producto(1L, "Laptop", 1500.0, 10),
                new Producto(2L, "Mouse", 50.0, 100)
        ));

        // Act
        var lista = productoService.listarTodos();

        // Assert
        assertEquals(2, lista.size());
        verify(productoRepository, times(1)).findAll();
    }

    // =========================================================
    // Paso 4: Pruebas de error y @ParameterizedTest
    // =========================================================

    @Test
    void buscarPorId_noExistente_lanzaRuntimeException() {
        // Arrange
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> productoService.buscarPorId(99L));

        assertTrue(ex.getMessage().contains("99"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n"})
    void crear_nombreInvalido_lanzaIllegalArgumentException(String nombre) {
        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> productoService.crear(nombre, 100.0, 5));

        // El repositorio NO debe ser llamado cuando la validación falla
        verifyNoInteractions(productoRepository);
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, -100.0, -0.01})
    void crear_precioInvalido_lanzaIllegalArgumentException(double precio) {
        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> productoService.crear("Producto", precio, 5));

        verifyNoInteractions(productoRepository);
    }

    @Test
    void crear_precioNulo_lanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> productoService.crear("Producto", null, 5));

        verifyNoInteractions(productoRepository);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -10, -100})
    void crear_stockNegativo_lanzaIllegalArgumentException(int stock) {
        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> productoService.crear("Producto", 100.0, stock));

        verifyNoInteractions(productoRepository);
    }

    @Test
    void crear_stockCero_esValido() {
        // Stock = 0 es válido (producto sin unidades disponibles)
        Producto guardado = new Producto(1L, "Producto", 100.0, 0);
        when(productoRepository.save(any(Producto.class))).thenReturn(guardado);

        Producto resultado = productoService.crear("Producto", 100.0, 0);

        assertNotNull(resultado);
        assertEquals(0, resultado.getStock());
    }

    @Test
    void actualizarStock_stockNegativo_lanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> productoService.actualizarStock(1L, -5));

        verifyNoInteractions(productoRepository);
    }

    @Test
    void eliminar_productoNoExistente_lanzaRuntimeException() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> productoService.eliminar(99L));

        verify(productoRepository, never()).deleteById(any());
    }

    // =========================================================
    // Paso 5: ArgumentCaptor y verificación avanzada
    // =========================================================

    @Test
    void crear_nombreConEspacios_guardaNombreNormalizado() {
        // Arrange: el repositorio retorna el objeto que recibe, con id asignado
        when(productoRepository.save(any())).thenAnswer(inv -> {
            Producto p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        // Act
        productoService.crear("  Laptop Pro  ", 1500.0, 5);

        // Assert: capturar el objeto enviado a save()
        verify(productoRepository).save(productoCaptor.capture());
        Producto capturado = productoCaptor.getValue();

        assertEquals("Laptop Pro", capturado.getNombre()); // nombre normalizado con strip()
        assertEquals(1500.0, capturado.getPrecio());
        // El id es null antes de persistir (se asigna en la respuesta del repositorio)
    }

    @Test
    void eliminar_productoExistente_llamaDeleteById() {
        // Arrange
        Producto producto = new Producto(1L, "Teclado", 80.0, 20);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        doNothing().when(productoRepository).deleteById(1L);

        // Act
        productoService.eliminar(1L);

        // Assert: ambos métodos deben llamarse exactamente una vez
        verify(productoRepository, times(1)).deleteById(1L);
        verify(productoRepository, times(1)).findById(1L);
    }

    @Test
    void actualizarStock_capturaProductoConNuevoStock() {
        // Arrange
        Producto existente = new Producto(1L, "Monitor", 300.0, 5);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(productoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        productoService.actualizarStock(1L, 25);

        // Assert con captor
        verify(productoRepository).save(productoCaptor.capture());
        Producto capturado = productoCaptor.getValue();

        assertEquals(25, capturado.getStock());
        assertEquals("Monitor", capturado.getNombre());
        assertEquals(1L, capturado.getId());
    }
}
