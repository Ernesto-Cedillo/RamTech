package com.example.ramtech.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VentasViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = VentaRepository(AppDatabase.obtenerInstancia(application))

    val ventas = repository.obtenerVentas().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val detalles = repository.obtenerDetalles().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun finalizarCompra(resultado: (error: String?) -> Unit) {
        viewModelScope.launch {
            resultado(repository.finalizarCompra())
        }
    }
}

