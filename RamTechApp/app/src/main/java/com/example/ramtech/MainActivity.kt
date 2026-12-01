package com.example.ramtech

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.ramtech.ui.theme.RamTechTheme
import com.example.ramtech.views.ArmadorView
import com.example.ramtech.views.screens.VentasView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RamTechTheme {
                var selected by remember { mutableIntStateOf(0) }
                Scaffold(modifier = Modifier.fillMaxSize(), bottomBar = {
                    NavigationBar {
                        NavigationBarItem(selected == 0, { selected = 0 }, label = { Text("Armador") }, icon = { Text("PC") })
                        NavigationBarItem(selected == 1, { selected = 1 }, label = { Text("Ventas") }, icon = { Text("$ ") })
                    }
                }) { padding ->
                    androidx.compose.foundation.layout.Column(Modifier.fillMaxSize().padding(padding)) {
                        if (selected == 0) ArmadorView() else VentasView()
                    }
                }
            }
        }
    }
}
