// Dependencia compartida del integrante 2, copiada del proyecto original.
// Integrante 1: AppDatabase requiere esta entidad y su DAO para compilar.
// Se conserva la definición original para integrar después el acceso de usuarios.
// ===== Sección del integrante 2: Acceso de usuarios, imagen RAMTECH y navegacion =====
package com.example.ramtech.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["username"], unique = true)]
)
data class Usuario(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val passwordHash: String,
    val salt: String
)

// ===== Fin de la sección del integrante 2 =====
