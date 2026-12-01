package com.example.ramtech.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

class VentaRepository(
    private val db: AppDatabase
) {
    private val productoDao = db.productoDao()
    private val carritoDao = db.carritoDao()
    private val ventaDao = db.ventaDao()

    fun obtenerVentas(): Flow<List<Venta>> = ventaDao.obtenerVentas()

    fun obtenerDetalles(): Flow<List<DetalleVenta>> = ventaDao.obtenerDetalles()

    suspend fun finalizarCompra(): String? {
        return try {
            db.withTransaction<String?> {
                val items = carritoDao.obtenerLista()
                if (items.isEmpty()) throw IllegalStateException("El carrito está vacío")

                val detalles = mutableListOf<DetalleVenta>()
                var total = 0.0

                for (item in items) {
                    val producto = productoDao.obtenerPorID(item.productoId)
                        ?: throw IllegalStateException("Un producto del carrito ya no existe")
                    if (productoDao.descontarExistencia(producto.id, item.cantidad) == 0) {
                        throw IllegalStateException("No hay existencia suficiente de ${producto.nombre}")
                    }

                    total += producto.precio * item.cantidad
                    detalles.add(
                        DetalleVenta(
                            ventaId = 0,
                            productoNombre = producto.nombre,
                            precioUnitario = producto.precio,
                            cantidad = item.cantidad
                        )
                    )
                }

                val ventaId = ventaDao.insertarVenta(
                    Venta(fecha = System.currentTimeMillis(), total = total)
                ).toInt()
                ventaDao.insertarDetalles(detalles.map { it.copy(ventaId = ventaId) })
                carritoDao.vaciar()
                null
            }
        } catch (e: IllegalStateException) {
            e.message
        }
    }
}

