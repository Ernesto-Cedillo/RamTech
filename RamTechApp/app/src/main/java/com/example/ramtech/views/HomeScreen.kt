package com.example.ramtech.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ramtech.views.components.BottomBar
import com.example.ramtech.views.screens.CarritoView
import com.example.ramtech.views.screens.CatalogoView
import com.example.ramtech.views.screens.ConfiguracionView

// Destinos que se abren desde la barra superior.
private const val PANTALLA_HISTORIAL = 5
private const val PANTALLA_CONFIGURACION = 6

@Composable
fun HomeScreen(onCerrarSesion: () -> Unit) {
    var selectedItem by remember { mutableStateOf(0) }
    var mensajeCarrito by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "RAMTECH",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 26.sp
                    )
                    Row {
                        IconButton(onClick = { selectedItem = PANTALLA_HISTORIAL }) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "Historial de ventas",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        IconButton(onClick = { selectedItem = PANTALLA_CONFIGURACION }) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Configuración",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            BottomBar(
                selectedItem = selectedItem,
                onItemSelected = { selectedItem = it }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedItem) {
                0 -> ModuloPendienteView("Inicio")
                1 -> CatalogoView()
                2 -> ModuloPendienteView("Armar PC")
                3 -> CarritoView(
                    mensaje = mensajeCarrito,
                    mensajeEsError = false,
                    procesando = false,
                    onFinalizar = {
                        mensajeCarrito = "El registro de la compra se habilitará al integrar el historial de ventas."
                    }
                )
                4 -> ModuloPendienteView("Inventario")
                PANTALLA_HISTORIAL -> ModuloPendienteView("Historial de ventas")
                PANTALLA_CONFIGURACION -> ConfiguracionView(onCerrarSesion = onCerrarSesion)
                else -> ModuloPendienteView("Inicio")
            }
        }
    }
}

@Composable
private fun ModuloPendienteView(nombre: String) {
    // La navegación queda lista; los integrantes responsables conectarán aquí sus pantallas.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(nombre, style = MaterialTheme.typography.headlineSmall)
                Text("Esta pantalla se conectará al integrar su módulo.")
            }
        }
    }
}
