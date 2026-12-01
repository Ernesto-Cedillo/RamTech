// ===== Sección del integrante 2: Acceso de usuarios, imagen RAMTECH y navegacion =====
package com.example.ramtech.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ramtech.R
import com.example.ramtech.data.AuthViewModel
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

@Composable
fun LoginView(
    usuarioInicial: String = "",
    mensajeInfo: String? = null,
    authViewModel: AuthViewModel = viewModel(),
    onLoginSuccess: () -> Unit,
    onCrearCuenta: () -> Unit
){

    var username by remember(usuarioInicial) { mutableStateOf(usuarioInicial) }
    var password = rememberTextFieldState()
    var error by remember { mutableStateOf<String?>(null) }
    var cargando by remember { mutableStateOf(false) }
    val miTipografia = FontFamily(
        Font(R.font.blackopsoneregular, FontWeight.Normal)
    )

    Column(
        modifier = Modifier.fillMaxSize()
            .padding(24.dp)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        colorResource(R.color.azul_oscuro),
                        colorResource(R.color.turquesa),
                        colorResource(R.color.azul_pastel),

                    )
                )
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Imagen de marca RAMTECH
        Text("RAMTECH",
            style =  MaterialTheme.typography.headlineMedium.copy(fontFamily = miTipografia)
        )
        Text("Componentes y accesorios para computadoras",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier.padding(20.dp) //Este padding funciona como margin
                .fillMaxWidth()
                .clip(shape = RoundedCornerShape(20.dp))
                .padding(10.dp)
                .background(
                    colorResource(R.color.azul_pastel_grisaseo),
                    shape = RoundedCornerShape(15.dp))
                .padding(20.dp)//Este padding funciona como padding
        ) {
            if (mensajeInfo != null) {
                Text(
                    text = mensajeInfo,
                    color = colorResource(R.color.azul_marino),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            OutlinedTextField(
                value = username,
                onValueChange = {
                    username = it
                    error = null
                },
                label = {
                    Text("Ingresa tu usuario")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            OutlinedSecureTextField(
                state = password,
                label = {
                    Text("Ingresa tu contraseña")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            if (error != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            Button(
                onClick = {
                    cargando = true
                    authViewModel.iniciarSesion(username, password.text.toString()) { mensajeError ->
                        cargando = false
                        if (mensajeError == null) {
                            onLoginSuccess()
                        } else {
                            error = mensajeError
                        }
                    }
                },
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.turquesa_oscuro),
                    contentColor = colorResource(R.color.white)
                )
            ) {
                Text("Iniciar Sesión")
            }

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            OutlinedButton(
                onClick = onCrearCuenta,
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Crear nueva cuenta")
            }

        }
    }

}

// ===== Fin de la sección del integrante 2 =====
