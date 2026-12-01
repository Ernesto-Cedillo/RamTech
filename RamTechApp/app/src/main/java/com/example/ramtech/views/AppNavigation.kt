// ===== Sección del integrante 2: Acceso de usuarios, imagen RAMTECH y navegacion =====
package com.example.ramtech.views

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation(){
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ){
        composable("login"){ backStackEntry ->
            // Si venimos de crear una cuenta, el registro nos deja aquí el usuario nuevo
            val usuarioNuevo by backStackEntry.savedStateHandle
                .getStateFlow<String?>("usuarioNuevo", null)
                .collectAsState()

            LoginView(
                usuarioInicial = usuarioNuevo.orEmpty(),
                mensajeInfo = if (usuarioNuevo != null) {
                    "Cuenta creada. Inicia sesión para continuar."
                } else null,
                onLoginSuccess = {
                    navController.navigate("home"){
                        popUpTo("login"){
                            inclusive = true
                        }
                    }
                },
                onCrearCuenta = {
                    navController.navigate("registro")
                }
            )
        }
        composable("registro"){
            RegistroView(
                onCuentaCreada = { username ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("usuarioNuevo", username)
                    navController.popBackStack()
                },
                onVolver = {
                    navController.popBackStack()
                }
            )
        }
        composable("home"){
            // Cerrar sesión: se regresa al login y se limpia la pantalla principal
            HomeScreen(
                onCerrarSesion = {
                    navController.navigate("login"){
                        popUpTo("home"){
                            inclusive = true
                        }
                    }
                }
            )
        }
    }
}

// ===== Fin de la sección del integrante 2 =====
