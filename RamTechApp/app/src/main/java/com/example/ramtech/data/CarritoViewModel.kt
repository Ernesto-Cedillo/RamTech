package com.example.ramtech.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
data class LineaCarrito(
    val producto: Producto,
    val cantidad: Int
) {
    val subtotal: Double
        get() = producto.precio * cantidad
}

class CarritoViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val db = AppDatabase.obtenerInstancia(application)
    private val repository = CarritoRepository(db.carritoDao())
    private val productoRepository = ProductoRepository(db.productoDao())
    val lineas: StateFlow<List<LineaCarrito>> = combine(
        productoRepository.obtenerTodos(),
        repository.obtenerTodos()
    ) { productos, items ->
        items.mapNotNull { item ->
            productos.firstOrNull { it.id == item.productoId }
                ?.let { LineaCarrito(it, item.cantidad) }
        }.sortedBy { it.producto.nombre }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )


    fun agregar(producto: Producto, cantidad: Int = 1, alTerminar: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            alTerminar(repository.agregar(producto, cantidad))
        }
    }


    fun agregarVarios(productos: List<Producto>, alTerminar: (agregados: Int, omitidos: Int) -> Unit) {
        viewModelScope.launch {
            var agregados = 0
            productos.forEach { if (repository.agregar(it, 1)) agregados++ }
            alTerminar(agregados, productos.size - agregados)
        }
    }

    fun cambiarCantidad(producto: Producto, nueva: Int) {
        viewModelScope.launch { repository.establecerCantidad(producto, nueva) }
    }

    fun quitar(productoId: Int) {
        viewModelScope.launch { repository.quitar(productoId) }
    }

    fun vaciar() {
        viewModelScope.launch { repository.vaciar() }
    }
}
