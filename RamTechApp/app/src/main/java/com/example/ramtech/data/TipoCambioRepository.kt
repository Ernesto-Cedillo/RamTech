// Integración del integrante 1: Leonardo (leonardocovarrubias547-eng).
// Adaptado del proyecto original al paquete compartido com.example.ramtech.
// ===== Sección del integrante 1: Base de datos local (Room): modelo y acceso a datos =====
package com.example.ramtech.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

// Tipo de cambio: cuántos pesos mexicanos (MXN) vale 1 dólar (USD)
data class TipoCambio(
    val tasa: Double,        // 1 USD = tasa MXN
    val fecha: String,       // Fecha que reporta la API (puede venir vacía)
    val obtenidoEn: Long     // Momento en que la app hizo la consulta (milisegundos)
)

// Consulta la API pública Frankfurter (sin llave) y guarda la última tasa en el teléfono
// para que la app siga mostrando pesos aunque no haya internet.
class TipoCambioRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("tipo_cambio", Context.MODE_PRIVATE)

    /** Última tasa guardada en el teléfono, o null si nunca se ha consultado. */
    fun leerGuardado(): TipoCambio? {
        val tasa = prefs.getString("tasa", null)?.toDoubleOrNull() ?: return null
        return TipoCambio(
            tasa = tasa,
            fecha = prefs.getString("fecha", "").orEmpty(),
            obtenidoEn = prefs.getLong("obtenidoEn", 0L)
        )
    }

    private fun guardar(info: TipoCambio) {
        prefs.edit()
            .putString("tasa", info.tasa.toString())
            .putString("fecha", info.fecha)
            .putLong("obtenidoEn", info.obtenidoEn)
            .apply()
    }

    /** Pide la tasa a internet. Devuelve Result: éxito con la tasa o fallo con el error. */
    suspend fun consultar(): Result<TipoCambio> = withContext(Dispatchers.IO) {
        runCatching {
            val conexion = URL(URL_API).openConnection() as HttpURLConnection
            try {
                conexion.requestMethod = "GET"
                conexion.connectTimeout = 10_000
                conexion.readTimeout = 10_000
                conexion.setRequestProperty("Accept", "application/json")

                if (conexion.responseCode != HttpURLConnection.HTTP_OK) {
                    throw IOException("Respuesta ${conexion.responseCode}")
                }

                val texto = conexion.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(texto)
                val tasa = json.getDouble("rate")   // la API devuelve el campo "rate"
                if (tasa <= 0.0) throw IOException("Tasa inválida")

                val info = TipoCambio(
                    tasa = tasa,
                    fecha = json.optString("date", ""),
                    obtenidoEn = System.currentTimeMillis()
                )
                guardar(info)
                info
            } finally {
                conexion.disconnect()
            }
        }
    }

    companion object {
        // Documentación: https://frankfurter.dev  (tasas de referencia, sin llave de API)
        private const val URL_API = "https://api.frankfurter.dev/v2/rate/usd/mxn"
    }
}

// ===== Fin de la sección del integrante 1 =====
