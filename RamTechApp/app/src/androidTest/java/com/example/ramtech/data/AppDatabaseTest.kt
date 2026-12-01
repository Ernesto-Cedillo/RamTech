// Integrante 1: pruebas de persistencia y migraciones con SQLite real en Android.
package com.example.ramtech.data

import android.content.Context
import android.content.ContextWrapper
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {
    private val context: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    private fun memoria(): AppDatabase =
        Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()

    private fun producto(nombre: String = "Memoria RAM", existencia: Int = 5) = Producto(
        nombre = nombre,
        descripcion = "Componente de prueba",
        precio = 40.0,
        existencia = existencia,
        categoria = "Memoria RAM"
    )

    @Test
    fun productosSeGuardanOrdenanEditanYEliminan() = runBlocking {
        val db = memoria()
        try {
            val dao = db.productoDao()
            dao.insertar(producto("zeta"))
            dao.insertar(producto("Alfa"))
            val lista = dao.obtenerTodos().first()
            assertEquals(listOf("Alfa", "zeta"), lista.map { it.nombre })
            assertEquals(Condiciones.NUEVO, lista.first().condicion)
            assertEquals("", lista.first().caracteristicas)
            dao.actualizar(lista.first().copy(existencia = 8, condicion = Condiciones.USADO))
            assertEquals(8, dao.obtenerPorID(lista.first().id)!!.existencia)
            assertEquals(Condiciones.USADO, dao.obtenerPorID(lista.first().id)!!.condicion)
            dao.eliminar(lista.last())
            assertEquals(1, dao.obtenerTodos().first().size)
        } finally {
            db.close()
        }
    }

    @Test
    fun descuentoRechazaFaltantesYCantidadesNoPositivas() = runBlocking {
        val db = memoria()
        try {
            val dao = db.productoDao()
            dao.insertar(producto(existencia = 3))
            val id = dao.obtenerTodos().first().single().id
            assertEquals(0, dao.descontarExistencia(id, 4))
            assertEquals(0, dao.descontarExistencia(id, -2))
            assertEquals(0, dao.descontarExistencia(id, 0))
            assertEquals(3, dao.obtenerPorID(id)!!.existencia)
            assertEquals(1, dao.descontarExistencia(id, 2))
            assertEquals(1, dao.obtenerPorID(id)!!.existencia)
            assertEquals(0, dao.descontarExistencia(id, 2))
        } finally {
            db.close()
        }
    }

    @Test
    fun carritoActualizaUnaFilaYPersisteAlReabrir() = runBlocking {
        val nombre = "integrante1-carrito-${UUID.randomUUID()}.db"
        var db = Room.databaseBuilder(context, AppDatabase::class.java, nombre).build()
        try {
            db.productoDao().insertar(producto())
            val id = db.productoDao().obtenerTodos().first().single().id
            db.carritoDao().guardar(ItemCarrito(id, 1))
            db.carritoDao().guardar(ItemCarrito(id, 3))
            assertEquals(listOf(ItemCarrito(id, 3)), db.carritoDao().obtenerLista())
            db.close()
            db = Room.databaseBuilder(context, AppDatabase::class.java, nombre).build()
            assertEquals(3, db.carritoDao().obtenerPorProducto(id)!!.cantidad)
            db.carritoDao().quitar(id)
            assertTrue(db.carritoDao().obtenerLista().isEmpty())
            db.carritoDao().guardar(ItemCarrito(id, 1))
            db.carritoDao().vaciar()
            assertTrue(db.carritoDao().obtenerLista().isEmpty())
        } finally {
            db.close()
            context.deleteDatabase(nombre)
        }
    }

    @Test
    fun detalleDeVentaConservaNombreYPrecioOriginales() = runBlocking {
        val db = memoria()
        try {
            db.productoDao().insertar(producto())
            val p = db.productoDao().obtenerTodos().first().single()
            val ventaId = db.ventaDao().insertarVenta(Venta(fecha = 1000L, total = 80.0)).toInt()
            db.ventaDao().insertarDetalles(listOf(DetalleVenta(
                ventaId = ventaId, productoNombre = p.nombre, precioUnitario = p.precio, cantidad = 2
            )))
            db.productoDao().actualizar(p.copy(nombre = "Nombre nuevo", precio = 90.0))
            db.productoDao().eliminar(p)
            val detalle = db.ventaDao().obtenerDetalles().first().single()
            assertEquals("Memoria RAM", detalle.productoNombre)
            assertEquals(40.0, detalle.precioUnitario, 0.0)
            assertEquals(80.0, db.ventaDao().obtenerVentas().first().single().total, 0.0)
        } finally {
            db.close()
        }
    }

    // Se construye una base anterior real y se abre con Room para que valide el esquema final.
    private suspend fun comprobarMigracion(versionAnterior: Int) {
        val nombre = "integrante1-migracion-${UUID.randomUUID()}.db"
        context.openOrCreateDatabase(nombre, Context.MODE_PRIVATE, null).use { anterior ->
            anterior.execSQL("CREATE TABLE productos (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nombre TEXT NOT NULL, descripcion TEXT NOT NULL, precio REAL NOT NULL, existencia INTEGER NOT NULL, categoria TEXT NOT NULL)")
            anterior.execSQL("INSERT INTO productos VALUES (12, 'RAM anterior', 'Conservar', 25.0, 7, 'Memoria RAM')")
            if (versionAnterior == 2) {
                anterior.execSQL("CREATE TABLE usuarios (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, username TEXT NOT NULL, passwordHash TEXT NOT NULL, salt TEXT NOT NULL)")
                anterior.execSQL("CREATE UNIQUE INDEX index_usuarios_username ON usuarios (username)")
                anterior.execSQL("INSERT INTO usuarios VALUES (4, 'usuario-anterior', 'hash-prueba', 'salt-prueba')")
            }
            anterior.version = versionAnterior
        }
        val db = Room.databaseBuilder(context, AppDatabase::class.java, nombre)
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)
            .build()
        try {
            val p = db.productoDao().obtenerPorID(12)!!
            assertEquals("RAM anterior", p.nombre)
            assertEquals(7, p.existencia)
            assertEquals(Condiciones.NUEVO, p.condicion)
            assertEquals("", p.caracteristicas)
            if (versionAnterior == 2) {
                assertEquals("hash-prueba", db.usuarioDao().obtenerPorUsername("usuario-anterior")!!.passwordHash)
            } else {
                db.usuarioDao().insertar(Usuario(username = "nuevo", passwordHash = "hash", salt = "salt"))
                assertNotNull(db.usuarioDao().obtenerPorUsername("nuevo"))
            }
            db.carritoDao().guardar(ItemCarrito(12, 1))
            assertEquals(1, db.carritoDao().obtenerLista().size)
            assertTrue(db.ventaDao().obtenerVentas().first().isEmpty())
            assertTrue(db.ventaDao().obtenerDetalles().first().isEmpty())
        } finally {
            db.close()
            context.deleteDatabase(nombre)
        }
    }

    @Test
    fun migracionDosATresConservaProductosYUsuarios() = runBlocking {
        comprobarMigracion(2)
    }

    @Test
    fun migracionUnoATresConservaProductosYCreaUsuarios() = runBlocking {
        comprobarMigracion(1)
    }

    @Test
    fun tipoCambioRecuperaUltimaTasaSinConexion() {
        // Preferencias exclusivas de esta prueba para no modificar la tasa de la aplicación.
        val nombre = "integrante1-tasa-${UUID.randomUUID()}"
        val contextoPrueba = object : ContextWrapper(context) {
            override fun getApplicationContext(): Context = this
            override fun getSharedPreferences(name: String, mode: Int) =
                super.getSharedPreferences(nombre, mode)
        }
        val prefs = contextoPrueba.getSharedPreferences("tipo_cambio", Context.MODE_PRIVATE)
        try {
            val repository = TipoCambioRepository(contextoPrueba)
            assertNull(repository.leerGuardado())
            prefs.edit().putString("tasa", "17.5").putString("fecha", "2026-11-30")
                .putLong("obtenidoEn", 1234L).commit()
            assertEquals(TipoCambio(17.5, "2026-11-30", 1234L), repository.leerGuardado())
        } finally {
            prefs.edit().clear().commit()
        }
    }
}
