package com.example.ramtech.data

import kotlinx.coroutines.flow.Flow

class CarritoRepository(
    private val carritoDAO: CarritoDAO
) {
    fun obtenerTodos(): Flow<List<ItemCarrito>> = carritoDAO.obtenerTodos()


    suspend fun agregar(producto: Producto, cantidad: Int): Boolean {
        val actual = carritoDAO.obtenerPorProducto(producto.id)?.cantidad ?: 0
        val nueva = minOf(actual + cantidad, producto.existencia)
        if (nueva <= actual) return false
        carritoDAO.guardar(ItemCarrito(producto.id, nueva))
        return true
    }


    suspend fun establecerCantidad(producto: Producto, cantidad: Int) {
        if (cantidad <= 0) {
            carritoDAO.quitar(producto.id)
        } else {
            carritoDAO.guardar(ItemCarrito(producto.id, minOf(cantidad, producto.existencia)))
        }
    }

    suspend fun quitar(productoId: Int) = carritoDAO.quitar(productoId)

    suspend fun vaciar() = carritoDAO.vaciar()
}
