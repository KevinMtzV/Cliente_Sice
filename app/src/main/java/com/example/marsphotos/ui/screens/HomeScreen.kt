package com.example.marsphotos.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable

fun SNScreen(
    snUiState: SNUiState,
    onLoginClick: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var matricula by remember { mutableStateOf("") }
    var contrasenia by remember { mutableStateOf("") }
    var tipoUsuario by remember { mutableStateOf("ALUMNO") }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Inicio de Sesión SICENET", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = matricula,
            onValueChange = { matricula = it },
            label = { Text("Matrícula") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = contrasenia,
            onValueChange = { contrasenia = it },
            label = { Text("Contraseña") },
            //visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        // Selector de RadioButtons...

        Button(
            onClick = { onLoginClick(matricula, contrasenia, tipoUsuario) },
            enabled = snUiState !is SNUiState.Loading
        ) {
            Text("Entrar")
        }

        // CORRECCIÓN DE LOS ERRORES DE COMPILACIÓN AQUÍ:
        when (snUiState) {
            is SNUiState.Idle -> {
                Text("Ingresa tus datos para comenzar")
            }
            is SNUiState.Loading -> {
                CircularProgressIndicator()
            }
            is SNUiState.Success -> {
                // Cambiamos .data por .perfilData que es como está en el ViewModel
                Text(text = "Perfil: ${snUiState.perfilData}")
            }
            is SNUiState.Error -> {
                Text(text = "Error al conectar con SICENET", color = Color.Red)
            }
        }
    }
}