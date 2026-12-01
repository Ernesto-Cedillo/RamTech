// ===== Sección del integrante 2: Acceso de usuarios, imagen RAMTECH y navegacion =====
package com.example.ramtech.views.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ramtech.data.TipoCambioViewModel
import com.example.ramtech.data.formatoTasa
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ConfiguracionView(
    onCerrarSesion: () -> Unit,
    tipoCambioViewModel: TipoCambioViewModel = viewModel()
){
    val tipoCambio by tipoCambioViewModel.tipoCambio.collectAsState()
    val cargando by tipoCambioViewModel.cargando.collectAsState()
    val error by tipoCambioViewModel.error.collectAsState()
    val tc = tipoCambio
    val mensajeError = error
    val formatoFecha = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Configuración",
            style = MaterialTheme.typography.headlineMedium)
        Text("RAMTECH guarda tu catálogo, carrito y ventas en este teléfono.")

        // Tipo de cambio obtenido de la API Frankfurter
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Tipo de cambio USD a MXN", style = MaterialTheme.typography.titleMedium)
                if (tc != null) {
                    Text("1 USD = ${formatoTasa(tc.tasa)} MXN")
                    if (tc.fecha.isNotBlank()) {
                        Text("Fecha de la tasa: ${tc.fecha}")
                    }
                    Text("Última consulta: ${formatoFecha.format(Date(tc.obtenidoEn))}")
                } else {
                    Text("Todavía no hay tipo de cambio guardado.")
                }
                if (mensajeError != null) {
                    Text(mensajeError, color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = { tipoCambioViewModel.actualizar() },
                    enabled = !cargando
                ) {
                    Text(if (cargando) "Actualizando..." else "Actualizar tipo de cambio")
                }
                Text(
                    "Los precios del catálogo están en dólares (USD). El equivalente en pesos es " +
                        "aproximado, con tasas de referencia. Fuente: Frankfurter (frankfurter.dev).",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Button(onClick = onCerrarSesion) {
            Text("Cerrar sesión")
        }
    }
}

@Preview
@Composable
fun PreviewConfigView(){
    ConfiguracionView(onCerrarSesion = {})
}

// ===== Fin de la sección del integrante 2 =====
