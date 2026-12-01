// ===== Sección del integrante 2: Acceso de usuarios, imagen RAMTECH y navegacion =====
package com.example.ramtech.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AuthViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val dao = AppDatabase.obtenerInstancia(application).usuarioDao()
    private val repository = UsuarioRepository(dao)

    // El usuario no distingue mayúsculas/minúsculas ni espacios en los extremos
    private fun normalizar(username: String) = username.trim().lowercase()

    /** resultado: null = éxito, de lo contrario el mensaje de error a mostrar. */
    fun registrar(
        username: String,
        password: String,
        confirmacion: String,
        resultado: (error: String?) -> Unit
    ) {
        val user = normalizar(username)
        when {
            user.length < 3 -> return resultado("El usuario debe tener al menos 3 caracteres")
            user.any { it.isWhitespace() } -> return resultado("El usuario no puede contener espacios")
            password.length < 6 -> return resultado("La contraseña debe tener al menos 6 caracteres")
            password != confirmacion -> return resultado("Las contraseñas no coinciden")
        }

        viewModelScope.launch {
            // PBKDF2 es costoso a propósito, así que se ejecuta fuera del hilo principal
            val creado = withContext(Dispatchers.Default) { repository.registrar(user, password) }
            resultado(if (creado) null else "Ese usuario ya existe")
        }
    }

    /** resultado: null = credenciales correctas, de lo contrario el mensaje de error. */
    fun iniciarSesion(
        username: String,
        password: String,
        resultado: (error: String?) -> Unit
    ) {
        val user = normalizar(username)
        if (user.isEmpty() || password.isEmpty()) {
            return resultado("Ingresa tu usuario y contraseña")
        }

        viewModelScope.launch {
            val valido = withContext(Dispatchers.Default) { repository.validarCredenciales(user, password) }
            resultado(if (valido) null else "Usuario o contraseña incorrectos")
        }
    }
}

// ===== Fin de la sección del integrante 2 =====
