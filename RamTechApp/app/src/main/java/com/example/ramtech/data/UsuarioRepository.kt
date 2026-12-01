// ===== Sección del integrante 2: Acceso de usuarios, imagen RAMTECH y navegacion =====
package com.example.ramtech.data

import android.database.sqlite.SQLiteConstraintException

class UsuarioRepository(
    private val usuarioDAO: UsuarioDAO
) {
    /** Devuelve true si se creó, false si el usuario ya existe. */
    suspend fun registrar(username: String, password: String): Boolean {
        if (usuarioDAO.obtenerPorUsername(username) != null) return false

        val salt = PasswordHasher.generarSalt()
        val hash = PasswordHasher.hash(password, salt)
        return try {
            usuarioDAO.insertar(Usuario(username = username, passwordHash = hash, salt = salt))
            true
        } catch (e: SQLiteConstraintException) {
            false
        }
    }

    /** Verifica que el usuario exista y que la contraseña coincida. */
    suspend fun validarCredenciales(username: String, password: String): Boolean {
        val usuario = usuarioDAO.obtenerPorUsername(username) ?: return false
        return PasswordHasher.verificar(password, usuario.salt, usuario.passwordHash)
    }
}

// ===== Fin de la sección del integrante 2 =====
