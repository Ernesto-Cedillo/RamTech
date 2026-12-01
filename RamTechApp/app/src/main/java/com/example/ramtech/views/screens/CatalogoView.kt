package com.example.ramtech.views.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ramtech.data.CarritoViewModel
import com.example.ramtech.data.Condiciones
import com.example.ramtech.data.Producto
import com.example.ramtech.data.ProductoViewModel
import com.example.ramtech.data.TipoCambioViewModel
import com.example.ramtech.data.formatoMoneda
import com.example.ramtech.data.formatoMxn
@Composable
fun CatalogoView(
    productoViewModel: ProductoViewModel = viewModel(),
    carritoViewModel: CarritoViewModel = viewModel(),
    tipoCambioViewModel: TipoCambioViewModel = viewModel()
){
    val productos by productoViewModel.productos.collectAsState()
    val tipoCambio by tipoCambioViewModel.tipoCambio.collectAsState()
    val context = LocalContext.current

    var busqueda by remember { mutableStateOf("") }
    var categoriaSel by remember { mutableStateOf<String?>(null) }
    var condicionSel by remember { mutableStateOf<String?>(null) }
    var detalle by remember { mutableStateOf<Producto?>(null) }
    val categorias = remember(productos) {
        productos.map { it.categoria }.distinct().sorted()
    }

    val filtrados = remember(productos, busqueda, categoriaSel, condicionSel) {
        productos.filter { p ->
            (categoriaSel == null || p.categoria == categoriaSel) &&
                (condicionSel == null || p.condicion == condicionSel) &&
                (busqueda.isBlank() ||
                    p.nombre.contains(busqueda, ignoreCase = true) ||
                    p.descripcion.contains(busqueda, ignoreCase = true) ||
                    p.categoria.contains(busqueda, ignoreCase = true))
        }
    }
    fun agregarAlCarrito(producto: Producto) {
        carritoViewModel.agregar(producto) { agregado ->
            val mensaje = if (agregado) {
                "${producto.nombre} agregado al carrito"
            } else {
                "No hay más existencia disponible de ${producto.nombre}"
            }
            Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Catálogo", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            label = { Text("Buscar producto") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = categoriaSel == null,
                    onClick = { categoriaSel = null },
                    label = { Text("Todas") }
                )
            }
            items(categorias) { categoria ->
                FilterChip(
                    selected = categoriaSel == categoria,
                    onClick = { categoriaSel = categoria },
                    label = { Text(categoria) }
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = condicionSel == null,
                onClick = { condicionSel = null },
                label = { Text("Todos") }
            )
            Condiciones.todas.forEach { condicion ->
                FilterChip(
                    selected = condicionSel == condicion,
                    onClick = { condicionSel = condicion },
                    label = { Text(condicion) }
                )
            }
        }

        if (filtrados.isEmpty()) {
            Text("No se encontraron productos")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = filtrados, key = { it.id }) { producto ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
                            Text("${producto.categoria} · ${producto.condicion}")
                            Text(
                                formatoMoneda(producto.precio),
                                style = MaterialTheme.typography.titleLarge
                            )
                            tipoCambio?.let { Text(formatoMxn(producto.precio, it.tasa)) }
                            if (producto.existencia > 0) {
                                Text("Disponibles: ${producto.existencia}")
                            } else {
                                Text("Agotado", color = MaterialTheme.colorScheme.error)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { detalle = producto }) {
                                    Text("Características")
                                }
                                Button(
                                    onClick = { agregarAlCarrito(producto) },
                                    enabled = producto.existencia > 0
                                ) {
                                    Text("Agregar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    detalle?.let { producto ->
        AlertDialog(
            onDismissRequest = { detalle = null },
            title = { Text(producto.nombre) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Categoría: ${producto.categoria}")
                    Text("Condición: ${producto.condicion}")
                    Text("Precio: ${formatoMoneda(producto.precio)}")
                    tipoCambio?.let { Text(formatoMxn(producto.precio, it.tasa)) }
                    Text("Existencia: ${producto.existencia}")
                    if (producto.descripcion.isNotBlank()) {
                        Text("Descripción: ${producto.descripcion}")
                    }
                    Text("Características:", style = MaterialTheme.typography.titleSmall)
                    Text(producto.caracteristicas.ifBlank { "Sin características registradas" })
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        agregarAlCarrito(producto)
                        detalle = null
                    },
                    enabled = producto.existencia > 0
                ) { Text("Agregar al carrito") }
            },
            dismissButton = {
                TextButton(onClick = { detalle = null }) { Text("Cerrar") }
            }
        )
    }
}
