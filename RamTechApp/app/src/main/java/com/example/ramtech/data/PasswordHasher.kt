// ===== Sección del integrante 2: Acceso de usuarios, imagen RAMTECH y navegacion =====
package com.example.ramtech.data

import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Las contraseñas nunca se guardan en texto plano: se guarda un hash PBKDF2
 * junto con un "salt" aleatorio distinto para cada usuario.
 */
object PasswordHasher {
    private const val ITERACIONES = 120_000
    private const val LONGITUD_BITS = 256

    fun generarSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hash(password: String, salt: String): String {
        val spec = PBEKeySpec(
            password.toCharArray(),
            Base64.decode(salt, Base64.NO_WRAP),
            ITERACIONES,
            LONGITUD_BITS
        )
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec)
            .encoded
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun verificar(password: String, salt: String, hashGuardado: String): Boolean {
        val calculado = hash(password, salt)
        // Comparación en tiempo constante
        return MessageDigest.isEqual(calculado.toByteArray(), hashGuardado.toByteArray())
    }
}

// ===== Fin de la sección del integrante 2 =====
