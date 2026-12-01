// Integración del integrante 1: Leonardo (leonardocovarrubias547-eng).
// Adaptado del proyecto original al paquete compartido com.example.ramtech.
// ===== Sección del integrante 1: Base de datos local (Room): modelo y acceso a datos =====
package com.example.ramtech.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        Producto::class,
        Usuario::class,
        ItemCarrito::class,
        Venta::class,
        DetalleVenta::class
    ],
    version = 3,
    exportSchema = false
)

abstract class AppDatabase : RoomDatabase(){

    abstract fun productoDao(): ProductoDAO
    abstract fun usuarioDao(): UsuarioDAO
    abstract fun carritoDao(): CarritoDAO
    abstract fun ventaDao(): VentaDAO

    companion object{
        @Volatile
        private var INSTANCE : AppDatabase? = null

        // v1 -> v2: se agrega la tabla de usuarios sin perder los productos existentes
        // Se exponen las migraciones para comprobarlas con datos de versiones anteriores.
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `usuarios` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`username` TEXT NOT NULL, " +
                        "`passwordHash` TEXT NOT NULL, " +
                        "`salt` TEXT NOT NULL)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_usuarios_username` " +
                        "ON `usuarios` (`username`)"
                )
            }
        }

        // v2 -> v3 (RAMTECH): condición y características de productos,
        // carrito persistente y registro de ventas. No se pierde ningún dato anterior.
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `productos` ADD COLUMN `condicion` TEXT NOT NULL DEFAULT 'Nuevo'")
                db.execSQL("ALTER TABLE `productos` ADD COLUMN `caracteristicas` TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `carrito` (" +
                        "`productoId` INTEGER NOT NULL, " +
                        "`cantidad` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`productoId`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `ventas` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`fecha` INTEGER NOT NULL, " +
                        "`total` REAL NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `detalle_venta` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`ventaId` INTEGER NOT NULL, " +
                        "`productoNombre` TEXT NOT NULL, " +
                        "`precioUnitario` REAL NOT NULL, " +
                        "`cantidad` INTEGER NOT NULL)"
                )
            }
        }

        fun obtenerInstancia(context: Context): AppDatabase{
            return INSTANCE ?: synchronized(this){
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "punto_venta_db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build().also { INSTANCE = it }
            }

        }
    }

}

// ===== Fin de la sección del integrante 1 =====
