package com.example.ramtech.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ramtech.views.ArmadorView
import com.example.ramtech.views.components.BottomBar
import com.example.ramtech.views.screens.CatalogoView
import com.example.ramtech.views.screens.ConfiguracionView
import com.example.ramtech.views.screens.InicioView
import com.example.ramtech.views.screens.ProductosView
import com.example.ramtech.views.screens.VentasView

private const val PANTALLA_CONFIGURACION = 5

@Composable
fun HomeScreen(onCerrarSesion: () -> Unit) {
    var selectedItem by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .background(Color.Black)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(start = 16.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("RAMTECH", color = Color.White, fontSize = 30.sp)
                    IconButton(onClick = { selectedItem = PANTALLA_CONFIGURACION }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Configuración",
                            tint = Color.White
                        )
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
                0 -> InicioView(onIrA = { selectedItem = it })
                1 -> CatalogoView()
                2 -> ArmadorView()
                3 -> VentasView()
                4 -> ProductosView()
                PANTALLA_CONFIGURACION -> ConfiguracionView(onCerrarSesion = onCerrarSesion)
                else -> InicioView(onIrA = { selectedItem = it })
            }
        }
    }
}
