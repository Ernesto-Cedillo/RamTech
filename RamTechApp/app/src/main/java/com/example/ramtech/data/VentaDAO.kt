// Integración del integrante 1: Leonardo (leonardocovarrubias547-eng).
// Adaptado del proyecto original al paquete compartido com.example.ramtech.
// ===== Sección del integrante 1: Base de datos local (Room): modelo y acceso a datos =====
package com.example.ramtech.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VentaDAO {

    @Insert
    suspend fun insertarVenta(venta: Venta): Long

    @Insert
    suspend fun insertarDetalles(detalles: List<DetalleVenta>)

    @Query("SELECT * FROM ventas ORDER BY fecha DESC")
    fun obtenerVentas(): Flow<List<Venta>>

    @Query("SELECT * FROM detalle_venta")
    fun obtenerDetalles(): Flow<List<DetalleVenta>>
}

// ===== Fin de la sección del integrante 1 =====
