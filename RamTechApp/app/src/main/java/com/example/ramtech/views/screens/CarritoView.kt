package com.example.ramtech.views.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ramtech.data.CarritoViewModel
import com.example.ramtech.data.LineaCarrito
import com.example.ramtech.data.TipoCambioViewModel
import com.example.ramtech.data.formatoMoneda
import com.example.ramtech.data.formatoMxn
@Composable
fun CarritoView(
    mensaje: String?,
    mensajeEsError: Boolean,
    procesando: Boolean,
    onFinalizar: () -> Unit,
    carritoViewModel: CarritoViewModel = viewModel(),
    tipoCambioViewModel: TipoCambioViewModel = viewModel()
){
    val lineas by carritoViewModel.lineas.collectAsState()
    val tipoCambio by tipoCambioViewModel.tipoCambio.collectAsState()
    val total = lineas.sumOf { it.subtotal }
    val hayExcedente = lineas.any { it.cantidad > it.producto.existencia }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (mensaje != null) {
            Text(
                text = mensaje,
                color = if (mensajeEsError) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary
            )
        }

        if (lineas.isEmpty()) {
            Text("Tu carrito está vacío. Agrega productos desde el catálogo o el armador de PC.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = lineas, key = { it.producto.id }) { linea ->
                    LineaCarritoItem(
                        linea = linea,
                        tasa = tipoCambio?.tasa,
                        onCambiar = { nueva -> carritoViewModel.cambiarCantidad(linea.producto, nueva) },
                        onQuitar = { carritoViewModel.quitar(linea.producto.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text("Total: ${formatoMoneda(total)}", style = MaterialTheme.typography.titleLarge)
            tipoCambio?.let {
                Text("${formatoMxn(total, it.tasa)} (con tasa de referencia diaria; conversión aproximada)")
            }

            if (hayExcedente) {
                Text(
                    "Hay productos con más cantidad que la existencia. Ajusta las cantidades.",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { carritoViewModel.vaciar() },
                    enabled = !procesando
                ) { Text("Vaciar carrito") }
                Button(
                    onClick = onFinalizar,
                    enabled = !procesando && !hayExcedente,
                    modifier = Modifier.weight(1f)
                ) { Text("Finalizar compra") }
            }
        }
    }
}

@Composable
private fun LineaCarritoItem(
    linea: LineaCarrito,
    tasa: Double?,
    onCambiar: (Int) -> Unit,
    onQuitar: () -> Unit
){
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(linea.producto.nombre, style = MaterialTheme.typography.titleMedium)
            Text("${linea.producto.condicion} · ${formatoMoneda(linea.producto.precio)} c/u")
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onCambiar(linea.cantidad - 1) }) {
                    Icon(Icons.Default.Remove, contentDescription = "Quitar uno")
                }
                Text("${linea.cantidad}", style = MaterialTheme.typography.titleMedium)
                IconButton(
                    onClick = { onCambiar(linea.cantidad + 1) },
                    enabled = linea.cantidad < linea.producto.existencia
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar uno")
                }
                Text(
                    formatoMoneda(linea.subtotal),
                    modifier = Modifier.weight(1f).padding(start = 8.dp)
                )
                IconButton(onClick = onQuitar) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar del carrito")
                }
            }
            if (tasa != null) {
                Text(formatoMxn(linea.subtotal, tasa), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
