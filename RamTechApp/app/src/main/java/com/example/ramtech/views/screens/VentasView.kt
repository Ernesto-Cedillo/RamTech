package com.example.ramtech.views.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ramtech.data.DetalleVenta
import com.example.ramtech.data.Venta
import com.example.ramtech.data.VentasViewModel
import com.example.ramtech.data.formatoMoneda
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
@Composable
fun VentasView(
    ventasViewModel: VentasViewModel = viewModel()
){
    var pestana by remember { mutableStateOf(0) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var mensajeEsError by remember { mutableStateOf(false) }
    var procesando by remember { mutableStateOf(false) }

    val ventas by ventasViewModel.ventas.collectAsState()
    val detalles by ventasViewModel.detalles.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = pestana) {
            Tab(
                selected = pestana == 0,
                onClick = { pestana = 0 },
                text = { Text("Carrito") }
            )
            Tab(
                selected = pestana == 1,
                onClick = { pestana = 1 },
                text = { Text("Historial") }
            )
        }

        when (pestana) {
            0 -> CarritoView(
                mensaje = mensaje,
                mensajeEsError = mensajeEsError,
                procesando = procesando,
                onFinalizar = {
                    procesando = true
                    ventasViewModel.finalizarCompra { error ->
                        procesando = false
                        mensajeEsError = error != null
                        mensaje = error ?: "¡Compra registrada con éxito!"
                    }
                }
            )
            else -> HistorialVentas(ventas = ventas, detalles = detalles)
        }
    }
}

@Composable
private fun HistorialVentas(
    ventas: List<Venta>,
    detalles: List<DetalleVenta>
){
    val formatoFecha = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val detallesPorVenta = remember(detalles) { detalles.groupBy { it.ventaId } }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Ventas realizadas: ${ventas.size}", style = MaterialTheme.typography.titleMedium)
        Text("Los montos del historial están en dólares (USD).", style = MaterialTheme.typography.bodySmall)
        if (ventas.isEmpty()) {
            Text("Todavía no hay ventas registradas.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = ventas, key = { it.id }) { venta ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Venta #${venta.id}", style = MaterialTheme.typography.titleMedium)
                            Text(formatoFecha.format(Date(venta.fecha)))
                            detallesPorVenta[venta.id].orEmpty().forEach { detalle ->
                                Text(
                                    "${detalle.cantidad} x ${detalle.productoNombre} — " +
                                        formatoMoneda(detalle.precioUnitario * detalle.cantidad)
                                )
                            }
                            Text(
                                "Total: ${formatoMoneda(venta.total)}",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewVentasView(){
    VentasView()
}

