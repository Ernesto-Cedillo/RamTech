// Integración del integrante 1: Leonardo (leonardocovarrubias547-eng).
// Adaptado del proyecto original al paquete compartido com.example.ramtech.
// ===== Sección del integrante 1: Base de datos local (Room): modelo y acceso a datos =====
package com.example.ramtech.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Locale

// Requisito: productos NUEVOS y USADOS + características de cada componente
@Entity(tableName = "productos")
data class Producto(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val existencia: Int,
    val categoria: String,
    // Los valores SQL coinciden con MIGRATION_2_3 en instalaciones nuevas y actualizadas.
    @ColumnInfo(defaultValue = "'Nuevo'")
    val condicion: String = Condiciones.NUEVO,   // "Nuevo" o "Usado"
    @ColumnInfo(defaultValue = "''")
    val caracteristicas: String = ""             // Ficha técnica, una característica por línea
)

object Condiciones {
    const val NUEVO = "Nuevo"
    const val USADO = "Usado"
    val todas = listOf(NUEVO, USADO)
}

object Categorias {
    // Categorías que se pueden elegir al registrar un producto
    val todas = listOf(
        "Procesador", "Tarjeta madre", "Memoria RAM", "Almacenamiento",
        "Tarjeta de video", "Fuente de poder", "Gabinete", "Enfriamiento",
        "Monitor", "Periféricos", "Accesorios"
    )

    // Piezas que forman una computadora (las usa el armador de PC)
    val paraArmado = listOf(
        "Procesador", "Tarjeta madre", "Memoria RAM", "Almacenamiento",
        "Tarjeta de video", "Fuente de poder", "Gabinete"
    )
}

object Inventario {
    // Con esta cantidad o menos se avisa "existencia baja"
    const val STOCK_BAJO = 3
}

// Los precios de los productos se capturan y guardan en DÓLARES (USD).
// Da formato de dólares: 1234.5 -> US$1,234.50
fun formatoMoneda(valor: Double): String =
    "US$" + String.format(Locale.US, "%,.2f", valor)

// Equivalente aproximado en pesos mexicanos: 10.0 USD con tasa 17.5 -> ≈ MXN $175.00
fun formatoMxn(valorUsd: Double, tasa: Double): String =
    "≈ MXN $" + String.format(Locale.US, "%,.2f", valorUsd * tasa)

// Muestra un monto (guardado en USD) en la moneda elegida: USD o MXN (si hay tasa disponible)
fun formatoMonto(valorUsd: Double, tasa: Double?, enMxn: Boolean): String =
    if (enMxn && tasa != null) "MXN $" + String.format(Locale.US, "%,.2f", valorUsd * tasa)
    else formatoMoneda(valorUsd)

// Muestra la tasa con 4 decimales: 17.5 -> 17.5000
fun formatoTasa(tasa: Double): String =
    String.format(Locale.US, "%.4f", tasa)

// ===== Fin de la sección del integrante 1 =====
