package com.example.ramtech.views.modules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ramtech.data.Categorias
import com.example.ramtech.data.Condiciones
import com.example.ramtech.data.Producto
import com.example.ramtech.data.formatoMxn

@Composable
fun ProductoFormScreen(
    productoEditar: Producto? = null,
    onGuardar: (Producto) -> Unit,
    onCancelar: () -> Unit,
    tasa: Double? = null
){

    var nombre by rememberSaveable(productoEditar?.id) {
        mutableStateOf(productoEditar?.nombre.orEmpty())
    }
    var descripcion by rememberSaveable(productoEditar?.id) {
        mutableStateOf(productoEditar?.descripcion.orEmpty())
    }
    // Se corrigió: antes un producto nuevo mostraba la palabra "null" en precio y existencia
    var precio by rememberSaveable(productoEditar?.id) {
        mutableStateOf(productoEditar?.precio?.toString().orEmpty())
    }
    var existencia by rememberSaveable(productoEditar?.id) {
        mutableStateOf(productoEditar?.existencia?.toString().orEmpty())
    }
    var categoria by rememberSaveable(productoEditar?.id) {
        mutableStateOf(productoEditar?.categoria.orEmpty())
    }
    var condicion by rememberSaveable(productoEditar?.id) {
        mutableStateOf(productoEditar?.condicion ?: Condiciones.NUEVO)
    }
    var caracteristicas by rememberSaveable(productoEditar?.id) {
        mutableStateOf(productoEditar?.caracteristicas.orEmpty())
    }
    var error by rememberSaveable{
        mutableStateOf("")
    }
    var menuCategoria by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (productoEditar == null){
                "Registrar Producto"
            } else{
                "Editar Producto"
            },
            style = MaterialTheme.typography.headlineSmall
        )
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth()
        )

        // Categoría: se elige de una lista para que el catálogo quede ordenado
        Box {
            OutlinedButton(
                onClick = { menuCategoria = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (categoria.isBlank()) "Selecciona la categoría" else "Categoría: $categoria")
            }
            DropdownMenu(
                expanded = menuCategoria,
                onDismissRequest = { menuCategoria = false }
            ) {
                Categorias.todas.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(opcion) },
                        onClick = {
                            categoria = opcion
                            menuCategoria = false
                        }
                    )
                }
            }
        }

        // Condición: producto nuevo o usado
        Text("Condición")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Condiciones.todas.forEach { opcion ->
                FilterChip(
                    selected = condicion == opcion,
                    onClick = { condicion = opcion },
                    label = { Text(opcion) }
                )
            }
        }

        OutlinedTextField(
            value = precio,
            onValueChange = { precio = it },
            label = { Text("Precio en dólares (USD)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        // Vista previa del precio en pesos mientras se escribe
        val precioPrevio = precio.toDoubleOrNull()
        if (tasa != null && precioPrevio != null && precioPrevio > 0.0) {
            Text(formatoMxn(precioPrevio, tasa), style = MaterialTheme.typography.bodySmall)
        }
        OutlinedTextField(
            value = existencia,
            onValueChange = { existencia = it },
            label = { Text("Existencia") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = caracteristicas,
            onValueChange = { caracteristicas = it },
            label = { Text("Características (una por línea)") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        if (error.isNotBlank()){
            Text(error, color = MaterialTheme.colorScheme.error)
        }
        Button(
            onClick = {
                val precioNumerico = precio.toDoubleOrNull()
                val existenciaNumerico = existencia.toIntOrNull()
                error = when{
                    nombre.isBlank() -> "Captura el nombre del producto"
                    categoria.isBlank() -> "Selecciona la categoría del producto"
                    precioNumerico == null || precioNumerico <= 0.0 -> "El precio debe ser un número mayor a cero"
                    existenciaNumerico == null || existenciaNumerico < 0 -> "La existencia debe ser un entero mayor o igual a cero"
                    else -> ""
                }
                if(error.isBlank()){
                    onGuardar(
                        Producto(
                            id = productoEditar?.id ?: 0,
                            nombre = nombre.trim(),
                            descripcion = descripcion.trim(),
                            precio = precioNumerico!!,
                            existencia = existenciaNumerico!!,
                            categoria = categoria.trim(),
                            condicion = condicion,
                            caracteristicas = caracteristicas.trim()
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar")
        }
        OutlinedButton(
            onClick = onCancelar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancelar")
        }
    }

}


