// ===== Sección del integrante 2: Acceso de usuarios, imagen RAMTECH y navegacion =====
package com.example.ramtech.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Estado global del tipo de cambio. Lo comparten Inicio, Inventario, Catálogo, Carrito,
// Armador y Configuración (todas viven en el mismo destino "home" y reciben la misma instancia).
class TipoCambioViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = TipoCambioRepository(application)

    // Arranca con la última tasa guardada (si existe), así hay pesos aun sin internet
    private val _tipoCambio = MutableStateFlow(repository.leerGuardado())
    val tipoCambio: StateFlow<TipoCambio?> = _tipoCambio.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        actualizar()   // al abrir la app se intenta traer la tasa más reciente
    }

    fun actualizar() {
        if (_cargando.value) return
        viewModelScope.launch {
            _cargando.value = true
            repository.consultar()
                .onSuccess {
                    _tipoCambio.value = it
                    _error.value = null
                }
                .onFailure {
                    _error.value = if (_tipoCambio.value == null) {
                        "No se pudo obtener el tipo de cambio. Revisa tu conexión a internet."
                    } else {
                        "No se pudo actualizar; se muestra el último tipo de cambio guardado."
                    }
                }
            _cargando.value = false
        }
    }
}

// ===== Fin de la sección del integrante 2 =====
