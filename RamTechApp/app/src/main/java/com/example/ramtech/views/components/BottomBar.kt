// ===== Sección del integrante 2: Acceso de usuarios, imagen RAMTECH y navegacion =====
package com.example.ramtech.views.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector


data class BottomItem(
    val title: String,
    val icon: ImageVector
)

@Composable
fun BottomBar(
    selectedItem: Int,
    onItemSelected: (Int) -> Unit
){
    // El orden debe coincidir con el "when" de HomeScreen
    val items = listOf(
        BottomItem(title = "Inicio", icon = Icons.Default.Home),
        BottomItem(title = "Catálogo", icon = Icons.Default.Search),
        BottomItem(title = "Armar PC", icon = Icons.Default.Build),
        BottomItem(title = "Carrito", icon = Icons.Default.ShoppingCart),
        BottomItem(title = "Inventario", icon = Icons.Default.Menu)
    )

    NavigationBar() {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedItem == index,
                onClick = {
                    onItemSelected(index)
                },
                icon = {
                    Icon(imageVector = item.icon, contentDescription = item.title)
                },
                label = {
                    Text(item.title)
                }
            )
        }
    }
}

// ===== Fin de la sección del integrante 2 =====
