// Integración del integrante 1: Leonardo (leonardocovarrubias547-eng).
// Adaptado del proyecto original al paquete compartido com.example.ramtech.
// ===== Sección del integrante 1: Base de datos local (Room): modelo y acceso a datos =====
package com.example.ramtech.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Encabezado de una venta ya realizada
@Entity(tableName = "ventas")
data class Venta(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fecha: Long,      // Milisegundos (System.currentTimeMillis())
    val total: Double
)

// Cada producto vendido; se guarda nombre y precio para que el historial no cambie
@Entity(tableName = "detalle_venta")
data class DetalleVenta(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val ventaId: Int,
    val productoNombre: String,
    val precioUnitario: Double,
    val cantidad: Int
)

// ===== Fin de la sección del integrante 1 =====
