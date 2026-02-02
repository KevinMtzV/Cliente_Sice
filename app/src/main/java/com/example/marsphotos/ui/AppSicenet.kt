package com.example.marsphotos.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel // ASEGÚRATE DE TENER ESTE IMPORT
import com.example.marsphotos.ui.screens.SNScreen
import com.example.marsphotos.ui.screens.SNViewModel

@Composable
fun AppSicenet(modifier: Modifier = Modifier) {
    // 1. Obtener el ViewModel correctamente especificando el tipo <SNViewModel>
    // y usando la Factory que definimos en el ViewModel
    val snViewModel: SNViewModel = viewModel(factory = SNViewModel.Factory)

    Scaffold(
        modifier = modifier.fillMaxSize()
    ) {
        // 2. Llamar a la pantalla de Login (SNScreen)
        SNScreen(
            snUiState = snViewModel.snUiState,
            onLoginClick = { mat, pass, tipo ->
                // Llamamos a la función del ViewModel
                snViewModel.loginYConsultarPerfil(mat, pass, tipo)
            },
            modifier = Modifier.padding(it)
        )
    }
}