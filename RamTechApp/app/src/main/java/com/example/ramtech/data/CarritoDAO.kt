// Integración del integrante 1: Leonardo (leonardocovarrubias547-eng).
// Adaptado del proyecto original al paquete compartido com.example.ramtech.
// ===== Sección del integrante 1: Base de datos local (Room): modelo y acceso a datos =====
package com.example.ramtech.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CarritoDAO {

    @Query("SELECT * FROM carrito")
    fun obtenerTodos(): Flow<List<ItemCarrito>>

    @Query("SELECT * FROM carrito")
    suspend fun obtenerLista(): List<ItemCarrito>

    @Query("SELECT * FROM carrito WHERE productoId = :productoId")
    suspend fun obtenerPorProducto(productoId: Int): ItemCarrito?

    // REPLACE: si el producto ya estaba en el carrito, se actualiza su cantidad
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(item: ItemCarrito)

    @Query("DELETE FROM carrito WHERE productoId = :productoId")
    suspend fun quitar(productoId: Int)

    @Query("DELETE FROM carrito")
    suspend fun vaciar()
}

// ===== Fin de la sección del integrante 1 =====
