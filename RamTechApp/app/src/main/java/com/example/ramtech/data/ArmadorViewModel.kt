package com.example.ramtech.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

object Armador {
    val USOS = listOf("Videojuegos", "Trabajo", "Estudio", "Actividades profesionales")
    fun sugerencia(uso: String): String = when (uso) {
        "Videojuegos" -> "Para videojuegos conviene priorizar la tarjeta de video y el procesador."
        "Trabajo" -> "Para trabajo conviene priorizar la memoria RAM y un almacenamiento rápido."
        "Estudio" -> "Para estudio conviene equilibrar costo y rendimiento; los componentes usados en buen estado ayudan a ahorrar."
        else -> "Para actividades profesionales conviene priorizar procesador, memoria RAM y una fuente confiable."
    }
}
class ArmadorViewModel : ViewModel() {
    var uso by mutableStateOf(Armador.USOS.first())
        private set

    var presupuesto by mutableStateOf("")
    var monedaPresupuesto by mutableStateOf("USD")
        private set

    fun elegirMoneda(moneda: String) {
        monedaPresupuesto = moneda
    }
    val seleccion = mutableStateMapOf<String, Int>()

    fun elegirUso(nuevoUso: String) {
        uso = nuevoUso
    }

    fun elegir(categoria: String, productoId: Int?) {
        if (productoId == null) seleccion.remove(categoria) else seleccion[categoria] = productoId
    }

    fun limpiar() {
        seleccion.clear()
    }
}

