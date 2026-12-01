// Integración del integrante 1: Leonardo (leonardocovarrubias547-eng).
// Adaptado del proyecto original al paquete compartido com.example.ramtech.
// ===== Sección del integrante 1: Base de datos local (Room): modelo y acceso a datos =====
package com.example.ramtech.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Una fila por producto que está en el carrito (se guarda en el teléfono)
@Entity(tableName = "carrito")
data class ItemCarrito(
    @PrimaryKey
    val productoId: Int,
    val cantidad: Int
)

// ===== Fin de la sección del integrante 1 =====
