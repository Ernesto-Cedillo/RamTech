// Integración del integrante 1: Leonardo (leonardocovarrubias547-eng).
// Adaptado del proyecto original al paquete compartido com.example.ramtech.
// ===== Sección del integrante 1: Base de datos local (Room): modelo y acceso a datos =====
package com.example.ramtech.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDAO{

    //Funciones para extraer información
    @Query("SELECT * FROM productos ORDER BY nombre COLLATE NOCASE")
    fun obtenerTodos(): Flow<List<Producto>>

    @Query("SELECT * FROM productos WHERE id = :id")
    suspend fun obtenerPorID(id: Int): Producto?

    @Insert
    suspend fun insertar(producto: Producto)

    @Update
    suspend fun actualizar(producto: Producto)

    @Delete
    suspend fun eliminar(producto: Producto)

    // Integrante 1: se rechazan cantidades no positivas para evitar aumentar el stock por error.
    // Descuenta existencia SOLO si alcanza. Devuelve cuántas filas cambió (0 = no alcanzó)
    @Query("UPDATE productos SET existencia = existencia - :cantidad WHERE id = :id AND :cantidad > 0 AND existencia >= :cantidad")
    suspend fun descontarExistencia(id: Int, cantidad: Int): Int
}

// ===== Fin de la sección del integrante 1 =====
