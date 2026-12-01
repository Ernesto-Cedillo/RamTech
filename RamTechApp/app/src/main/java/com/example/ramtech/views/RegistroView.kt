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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ramtech.R
import com.example.ramtech.data.AuthViewModel

@Composable
fun RegistroView(
    authViewModel: AuthViewModel = viewModel(),
    onCuentaCreada: (username: String) -> Unit,
    onVolver: () -> Unit
){
    var username by remember { mutableStateOf("") }
    val password = rememberTextFieldState()
    val confirmacion = rememberTextFieldState()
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
            )
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Crear cuenta",
            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = miTipografia)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier.padding(20.dp)
                .fillMaxWidth()
                .clip(shape = RoundedCornerShape(20.dp))
                .padding(10.dp)
                .background(
                    colorResource(R.color.azul_pastel_grisaseo),
                    shape = RoundedCornerShape(15.dp))
                .padding(20.dp)
        ) {
            OutlinedTextField(
                value = username,
                onValueChange = {
                    username = it
                    error = null
                },
                label = { Text("Elige un usuario") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedSecureTextField(
                state = password,
                label = { Text("Contraseña (mín. 6 caracteres)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedSecureTextField(
                state = confirmacion,
                label = { Text("Confirma tu contraseña") },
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

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    cargando = true
                    authViewModel.registrar(
                        username,
                        password.text.toString(),
                        confirmacion.text.toString()
                    ) { mensajeError ->
                        cargando = false
                        if (mensajeError == null) {
                            onCuentaCreada(username.trim().lowercase())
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
                Text("Registrarme")
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onVolver,
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ya tengo cuenta")
            }
        }
    }
}

// ===== Fin de la sección del integrante 2 =====
