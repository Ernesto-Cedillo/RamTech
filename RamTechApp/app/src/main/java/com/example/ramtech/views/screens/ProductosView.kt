package com.example.ramtech.views.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ramtech.data.Inventario
import com.example.ramtech.data.Producto
import com.example.ramtech.data.ProductoViewModel
import com.example.ramtech.data.TipoCambioViewModel
import com.example.ramtech.data.formatoMoneda
import com.example.ramtech.data.formatoMxn
import com.example.ramtech.views.modules.ProductoFormScreen
import kotlin.collections.filter

@Composable
fun ProductosView(
    productovViewModel: ProductoViewModel = viewModel(),
    tipoCambioViewModel: TipoCambioViewModel = viewModel()
){
    val productos by productovViewModel.productos.collectAsState()
    val tipoCambio by tipoCambioViewModel.tipoCambio.collectAsState()

    var mostrarFormulario by remember { mutableStateOf(false) }
    var productoEditar by remember { mutableStateOf<Producto?>(null) }
    var productoAEliminar by remember { mutableStateOf<Producto?>(null) }
    var busqueda by remember { mutableStateOf("") }

    val filtrados = remember(productos, busqueda) {
        productos.filter {
            busqueda.isBlank() ||
                it.nombre.contains(busqueda, ignoreCase = true) ||
                it.categoria.contains(busqueda, ignoreCase = true)
        }
    }

    productoAEliminar?.let { producto ->
        AlertDialog(
            onDismissRequest = { productoAEliminar = null },
            title = { Text("Eliminar producto") },
            text = { Text("¿Seguro que deseas eliminar \"${producto.nombre}\" del inventario?") },
            confirmButton = {
                TextButton(onClick = {
                    productovViewModel.eliminar(producto)
                    productoAEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { productoAEliminar = null }) { Text("Cancelar") }
            }
        )
    }

    if (mostrarFormulario){
        ProductoFormScreen(
            productoEditar = productoEditar,
            tasa = tipoCambio?.tasa,
            onGuardar = { producto ->
                productovViewModel.guardar(producto){
                    mostrarFormulario = false
                    productoEditar = null
                }
            },
            onCancelar = {
                mostrarFormulario = false
                productoEditar = null
            }
        )
    }else{
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(16.dp)
        ) {
            Text("Inventario", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Productos: ${productos.size} · Unidades: ${productos.sumOf { it.existencia }} · " +
                    "Valor: ${formatoMoneda(productos.sumOf { it.precio * it.existencia })}"
            )
            Button(
                onClick = {
                    productoEditar = null
                    mostrarFormulario = true
                },
                modifier = Modifier.fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Text("Agregar Producto")
            }
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar por nombre o categoría") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (filtrados.isEmpty()){
                Text("Sin registros", modifier = Modifier.padding(top = 12.dp))
            }else{
                LazyColumn(
                    modifier = Modifier.weight(1f).padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = filtrados,
                        key = { it.id }
                    ){ producto ->
                        ProductoItem(
                            producto,
                            tasa = tipoCambio?.tasa,
                            onEditar = {
                                productoEditar = producto
                                mostrarFormulario = true
                            },
                            onEliminar = {
                                productoAEliminar = producto
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductoItem(
    producto: Producto,
    tasa: Double?,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
){
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
            Text("Categoría: ${producto.categoria} · ${producto.condicion}")
            Text("Precio: ${formatoMoneda(producto.precio)}")
            if (tasa != null) {
                Text(formatoMxn(producto.precio, tasa))
            }
            if (producto.existencia <= Inventario.STOCK_BAJO){
                Text(
                    "Existencia baja: ${producto.existencia}",
                    color = MaterialTheme.colorScheme.error
                )
            }else{
                Text("Existencia: ${producto.existencia}")
            }
            if (producto.descripcion.isNotBlank()){
                Text("Descripción: ${producto.descripcion}")
            }
            if (producto.caracteristicas.isNotBlank()){
                Text("Características:")
                Text(producto.caracteristicas)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = onEditar) {
                    Text("Editar")
                }
                OutlinedButton(
                    onClick = onEliminar
                ) {
                    Text("Eliminar")
                }
            }
        }
    }
}

