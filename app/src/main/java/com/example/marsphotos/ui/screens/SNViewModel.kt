package com.example.marsphotos.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.marsphotos.MarsPhotosApplication
import com.example.marsphotos.data.SNRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface SNUiState {
    data class Success(val perfilData: String) : SNUiState
    object Error : SNUiState
    object Loading : SNUiState
    object Idle : SNUiState
}

class SNViewModel(private val snRepository: SNRepository) : ViewModel() {

    var snUiState: SNUiState by mutableStateOf(SNUiState.Idle)
        private set

    /**
     * Intenta hacer login con matrícula, pass y tipo.
     * Si el login es exitoso, procede a consultar el perfil automáticamente.
     */
    fun loginYConsultarPerfil(matricula: String, contrasenia: String, tipo: String) {
        viewModelScope.launch(Dispatchers.IO) {
            snUiState = SNUiState.Loading
            try {
                // 1. Intentar Autenticación enviando los 3 parámetros requeridos
                val loginResponse = snRepository.acceso(matricula, contrasenia, tipo)

                // Verificamos si la respuesta del servidor indica éxito
                if (loginResponse.contains("\"acceso\":true")) {
                    // 2. Si el acceso es verdadero, traemos el perfil
                    val perfil = snRepository.profile()
                    snUiState = SNUiState.Success(perfil)
                } else {
                    // Si el servidor responde pero el acceso es falso (como el error VI que viste)
                    snUiState = SNUiState.Error
                }

            } catch (e: IOException) {
                snUiState = SNUiState.Error
            } catch (e: HttpException) {
                snUiState = SNUiState.Error
            } catch (e: Exception) {
                snUiState = SNUiState.Error
            }
        }
    }

    /**
     * Factory para instanciar el ViewModel con el repositorio del contenedor
     */
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as MarsPhotosApplication)
                val snRepository = application.container.snRepository
                SNViewModel(snRepository = snRepository)
            }
        }
    }
}