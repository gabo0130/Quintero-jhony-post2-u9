package com.universidad.productosservice.service;

import com.universidad.productosservice.domain.Producto;

import java.util.List;

public interface ProductoService {

    /**
     * Crea un nuevo producto con validaciones de negocio.
     *
     * @param nombre nombre del producto (no vacío)
     * @param precio precio del producto (mayor a cero)
     * @param stock  cantidad disponible (no negativa)
     * @return el producto persistido con su ID generado
     * @throws IllegalArgumentException si algún campo no es válido
     */
    Producto crear(String nombre, Double precio, Integer stock);

    /**
     * Busca un producto por su ID.
     *
     * @param id identificador del producto
     * @return el producto encontrado
     * @throws RuntimeException si el producto no existe
     */
    Producto buscarPorId(Long id);

    /**
     * Actualiza el stock de un producto existente.
     *
     * @param id         identificador del producto
     * @param nuevoStock nuevo valor de stock (no negativo)
     * @return el producto actualizado
     * @throws IllegalArgumentException si el stock es negativo
     * @throws RuntimeException         si el producto no existe
     */
    Producto actualizarStock(Long id, Integer nuevoStock);

    /**
     * Elimina un producto por su ID.
     *
     * @param id identificador del producto
     * @throws RuntimeException si el producto no existe
     */
    void eliminar(Long id);

    /**
     * Lista todos los productos disponibles.
     *
     * @return lista de productos
     */
    List<Producto> listarTodos();
}
