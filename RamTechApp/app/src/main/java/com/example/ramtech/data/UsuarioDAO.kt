// Dependencia compartida del integrante 2, copiada del proyecto original.
// Integrante 1: AppDatabase requiere esta entidad y su DAO para compilar.
// Se conserva la definición original para integrar después el acceso de usuarios.
// ===== Sección del integrante 2: Acceso de usuarios, imagen RAMTECH y navegacion =====
package com.example.ramtech.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface UsuarioDAO {

    @Query("SELECT * FROM usuarios WHERE username = :username LIMIT 1")
    suspend fun obtenerPorUsername(username: String): Usuario?

    // Si el username ya existe (índice único) lanza SQLiteConstraintException
    @Insert
    suspend fun insertar(usuario: Usuario)
}

// ===== Fin de la sección del integrante 2 =====
