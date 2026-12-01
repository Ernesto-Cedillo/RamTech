package com.example.ramtech.views

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ramtech.data.Armador
import com.example.ramtech.data.ArmadorViewModel
import com.example.ramtech.data.CarritoViewModel
import com.example.ramtech.data.Categorias
import com.example.ramtech.data.Producto
import com.example.ramtech.data.ProductoViewModel
import com.example.ramtech.data.TipoCambioViewModel
import com.example.ramtech.data.formatoMoneda
import com.example.ramtech.data.formatoMonto
import com.example.ramtech.data.formatoMxn
@Composable
fun ArmadorView(
    productoViewModel: ProductoViewModel = viewModel(),
    carritoViewModel: CarritoViewModel = viewModel(),
    armadorViewModel: ArmadorViewModel = viewModel(),
    tipoCambioViewModel: TipoCambioViewModel = viewModel()
){
    val productos by productoViewModel.productos.collectAsState()
    val tipoCambio by tipoCambioViewModel.tipoCambio.collectAsState()
    val tasa = tipoCambio?.tasa
    val context = LocalContext.current
    var categoriaAbierta by remember { mutableStateOf<String?>(null) }
    val elegidos: Map<String, Producto> = Categorias.paraArmado.mapNotNull { categoria ->
        val id = armadorViewModel.seleccion[categoria]
        productos.firstOrNull { it.id == id }?.let { categoria to it }
    }.toMap()

    val total = elegidos.values.sumOf { it.precio }
    val presupuestoCapturado = armadorViewModel.presupuesto.toDoubleOrNull()
    val enMxn = armadorViewModel.monedaPresupuesto == "MXN" && tasa != null
    val presupuestoUsd = if (presupuestoCapturado == null) null
        else if (enMxn && tasa != null) presupuestoCapturado / tasa
        else presupuestoCapturado

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Arma tu PC", style = MaterialTheme.typography.headlineSmall)
            Text("Elige para qué la usarás, tu presupuesto y una pieza por categoría.")
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Armador.USOS) { uso ->
                    FilterChip(
                        selected = armadorViewModel.uso == uso,
                        onClick = { armadorViewModel.elegirUso(uso) },
                        label = { Text(uso) }
                    )
                }
            }
        }
        item {
            Text(Armador.sugerencia(armadorViewModel.uso))
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !enMxn,
                        onClick = { armadorViewModel.elegirMoneda("USD") },
                        label = { Text("USD") }
                    )
                    FilterChip(
                        selected = enMxn,
                        onClick = { armadorViewModel.elegirMoneda("MXN") },
                        enabled = tasa != null,
                        label = { Text("MXN") }
                    )
                }
                OutlinedTextField(
                    value = armadorViewModel.presupuesto,
                    onValueChange = { armadorViewModel.presupuesto = it },
                    label = { Text("Presupuesto (opcional, en ${if (enMxn) "MXN" else "USD"})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        items(Categorias.paraArmado) { categoria ->
            SlotComponente(
                categoria = categoria,
                elegido = elegidos[categoria],
                onElegir = { categoriaAbierta = categoria }
            )
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Resumen de tu configuración", style = MaterialTheme.typography.titleMedium)
                    Text("Uso: ${armadorViewModel.uso}")
                    Text("Piezas elegidas: ${elegidos.size} de ${Categorias.paraArmado.size}")
                    Text("Total: ${formatoMoneda(total)}", style = MaterialTheme.typography.titleLarge)
                    if (tasa != null) {
                        Text(formatoMxn(total, tasa))
                    }
                    if (presupuestoUsd != null && presupuestoUsd > 0.0) {
                        if (total <= presupuestoUsd) {
                            Text("Te sobran ${formatoMonto(presupuestoUsd - total, tasa, enMxn)} de tu presupuesto")
                        } else {
                            Text(
                                "Te pasas ${formatoMonto(total - presupuestoUsd, tasa, enMxn)} de tu presupuesto",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    Text("Revisa en las características de cada pieza que sean compatibles entre sí (por ejemplo, el socket del procesador).")
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { armadorViewModel.limpiar() },
                    enabled = elegidos.isNotEmpty()
                ) { Text("Limpiar") }
                Button(
                    onClick = {
                        carritoViewModel.agregarVarios(elegidos.values.toList()) { agregados, omitidos ->
                            val mensaje = if (omitidos == 0) {
                                "Se agregaron $agregados piezas al carrito"
                            } else {
                                "Agregadas: $agregados. Sin existencia suficiente: $omitidos"
                            }
                            Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show()
                        }
                    },
                    enabled = elegidos.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) { Text("Agregar todo al carrito") }
            }
        }
    }
    categoriaAbierta?.let { categoria ->
        val opciones = productos.filter { it.categoria == categoria && it.existencia > 0 }
        AlertDialog(
            onDismissRequest = { categoriaAbierta = null },
            title = { Text("Elige: $categoria") },
            text = {
                if (opciones.isEmpty()) {
                    Text("No hay productos disponibles en esta categoría.")
                } else {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 380.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        opciones.forEach { producto ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        armadorViewModel.elegir(categoria, producto.id)
                                        categoriaAbierta = null
                                    }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(producto.nombre, style = MaterialTheme.typography.titleSmall)
                                    Text("${producto.condicion} · ${formatoMoneda(producto.precio)}")
                                    if (producto.caracteristicas.isNotBlank()) {
                                        Text(producto.caracteristicas)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { categoriaAbierta = null }) { Text("Cerrar") }
            },
            dismissButton = {
                if (armadorViewModel.seleccion[categoria] != null) {
                    TextButton(onClick = {
                        armadorViewModel.elegir(categoria, null)
                        categoriaAbierta = null
                    }) { Text("Quitar selección") }
                }
            }
        )
    }
}

@Composable
private fun SlotComponente(
    categoria: String,
    elegido: Producto?,
    onElegir: () -> Unit
){
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(categoria, style = MaterialTheme.typography.titleMedium)
            if (elegido == null) {
                Text("Sin seleccionar")
            } else {
                Text(elegido.nombre)
                Text("${elegido.condicion} · ${formatoMoneda(elegido.precio)}")
            }
            OutlinedButton(onClick = onElegir) {
                Text(if (elegido == null) "Elegir" else "Cambiar")
            }
        }
    }
}

