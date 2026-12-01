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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ramtech.data.Condiciones
import com.example.ramtech.data.Inventario
import com.example.ramtech.data.ProductoViewModel
import com.example.ramtech.data.TipoCambioViewModel
import com.example.ramtech.data.formatoTasa

@Composable
fun InicioView(
    onIrA: (Int) -> Unit,
    productoViewModel: ProductoViewModel = viewModel(),
    tipoCambioViewModel: TipoCambioViewModel = viewModel()
){
    val productos by productoViewModel.productos.collectAsState()
    val tipoCambio by tipoCambioViewModel.tipoCambio.collectAsState()
    val tc = tipoCambio
    val nuevos = productos.count { it.condicion == Condiciones.NUEVO }
    val usados = productos.count { it.condicion == Condiciones.USADO }
    val bajoStock = productos.count { it.existencia <= Inventario.STOCK_BAJO }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Bienvenido a RAMTECH",
            style = MaterialTheme.typography.headlineMedium
        )
        Text("Componentes y accesorios para computadoras: productos nuevos y usados " +
            "en excelentes condiciones, a precios accesibles.")

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Resumen del inventario", style = MaterialTheme.typography.titleMedium)
                Text("Productos registrados: ${productos.size}")
                Text("Nuevos: $nuevos · Usados: $usados")
                Text("Con existencia baja: $bajoStock")
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Tipo de cambio", style = MaterialTheme.typography.titleMedium)
                if (tc != null) {
                    Text("1 USD = ${formatoTasa(tc.tasa)} MXN")
                    if (tc.fecha.isNotBlank()) {
                        Text("Fecha de la tasa: ${tc.fecha}", style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    Text("Sin tipo de cambio todavía (se necesita internet la primera vez).")
                }
            }
        }

        Button(onClick = { onIrA(1) }, modifier = Modifier.fillMaxWidth()) {
            Text("Ver catálogo")
        }
        Button(onClick = { onIrA(2) }, modifier = Modifier.fillMaxWidth()) {
            Text("Armar mi PC personalizada")
        }
        OutlinedButton(onClick = { onIrA(4) }, modifier = Modifier.fillMaxWidth()) {
            Text("Administrar inventario")
        }
    }
}

