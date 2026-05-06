package com.universidad.productosservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.universidad.productosservice.domain.Producto;
import com.universidad.productosservice.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductoController.class)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductoService productoService;

    @Test
    void listarProductos_retorna200ConLista() throws Exception {
        List<Producto> lista = List.of(
                new Producto(1L, "Laptop", 1500.0, 10),
                new Producto(2L, "Mouse", 50.0, 100));

        when(productoService.listarTodos()).thenReturn(lista);

        mockMvc.perform(get("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Laptop"))
                .andExpect(jsonPath("$[1].nombre").value("Mouse"));
    }

    @Test
    void listarProductos_listaVacia_retorna200ConArregloVacio() throws Exception {
        when(productoService.listarTodos()).thenReturn(List.of());

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void buscarProducto_existente_retorna200() throws Exception {
        Producto producto = new Producto(1L, "Teclado", 80.0, 50);
        when(productoService.buscarPorId(1L)).thenReturn(producto);

        mockMvc.perform(get("/api/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Teclado"))
                .andExpect(jsonPath("$.precio").value(80.0));
    }

    @Test
    void buscarProducto_noExistente_retorna404() throws Exception {
        when(productoService.buscarPorId(99L))
                .thenThrow(new RuntimeException("Producto no encontrado: 99"));

        mockMvc.perform(get("/api/productos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void crearProducto_datosValidos_retorna201() throws Exception {
        Producto creado = new Producto(1L, "Tablet", 800.0, 5);
        when(productoService.crear(anyString(), anyDouble(), anyInt()))
                .thenReturn(creado);

        String json = """
                {"nombre":"Tablet","precio":800.0,"stock":5}""";

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Tablet"))
                .andExpect(jsonPath("$.precio").value(800.0));
    }

    @Test
    void crearProducto_nombreVacio_retorna400() throws Exception {
        when(productoService.crear(eq(""), anyDouble(), anyInt()))
                .thenThrow(new IllegalArgumentException("El nombre no puede estar vacio"));

        String json = """
                {"nombre":"","precio":100.0,"stock":5}""";

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void actualizarStock_valido_retorna200() throws Exception {
        Producto actualizado = new Producto(1L, "Monitor", 300.0, 25);
        when(productoService.actualizarStock(1L, 25)).thenReturn(actualizado);

        String json = """
                {"stock":25}""";

        mockMvc.perform(patch("/api/productos/1/stock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(25));
    }

    @Test
    void eliminarProducto_existente_retorna204() throws Exception {
        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void eliminarProducto_noExistente_retorna404() throws Exception {
        org.mockito.Mockito.doThrow(new RuntimeException("Producto no encontrado: 99"))
                .when(productoService).eliminar(99L);

        mockMvc.perform(delete("/api/productos/99"))
                .andExpect(status().isNotFound());
    }
}
