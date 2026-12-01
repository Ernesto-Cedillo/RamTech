package com.example.ramtech

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ramtech.ui.theme.RamTechTheme
import com.example.ramtech.views.AppNavigation

// Integrante 2: punto de entrada y tema global de la aplicación.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RamTechTheme {
                AppNavigation()
            }
        }
    }
}
