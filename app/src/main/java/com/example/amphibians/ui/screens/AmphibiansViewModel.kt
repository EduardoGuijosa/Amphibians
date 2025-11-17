/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.amphibians.ui.screens

// Importa funciones para manejar estados en Compose (delegados get y set)
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
// ViewModel base de Android Architecture Components
import androidx.lifecycle.ViewModel
// Proveedor de ViewModels (permite crear instancias con dependencias)
import androidx.lifecycle.ViewModelProvider
// Alcance de corrutinas ligado al ciclo de vida del ViewModel
import androidx.lifecycle.viewModelScope
// Funciones para inicializar ViewModels con un factory DSL
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
// Importa la clase Application personalizada de la app
import com.example.amphibians.AmphibiansApplication
// Repositorio encargado de obtener los datos de anfibios (API)
import com.example.amphibians.data.AmphibiansRepository
// Modelo de datos que representa un anfibio
import com.example.amphibians.model.Amphibian
// Para lanzar corrutinas
import kotlinx.coroutines.launch
// Excepción cuando Retrofit recibe una respuesta HTTP no exitosa
import retrofit2.HttpException
// Excepción cuando hay problemas de red (sin conexión, timeout, etc.)
import java.io.IOException

/**
 * Estado de la UI para la pantalla Home
 * (sellado para tener estados definidos y seguros)
 */
sealed interface AmphibiansUiState {
    // Estado cuando la carga fue exitosa; guarda una lista de Amphibian
    data class Success(val amphibians: List<Amphibian>) : AmphibiansUiState
    // Estado cuando ocurre un error en la solicitud
    object Error : AmphibiansUiState
    // Estado cuando se está cargando la información
    object Loading : AmphibiansUiState
}

/**
 * ViewModel que contiene los datos de la app y el método para obtenerlos
 */
class AmphibiansViewModel(private val amphibiansRepository: AmphibiansRepository) : ViewModel() {

    // Variable de estado observable para la UI
    // Comienza en Loading y se actualiza según el resultado
    var amphibiansUiState: AmphibiansUiState by mutableStateOf(AmphibiansUiState.Loading)
        private set // Solo el ViewModel puede modificar este valor
    init {
        // Cuando el ViewModel se crea, automáticamente carga los anfibios
        getAmphibians()
    }

    // Función que solicita los anfibios al repositorio
    fun getAmphibians() {
        // Lanza una corrutina en el alcance del ViewModel
        viewModelScope.launch {
            amphibiansUiState = AmphibiansUiState.Loading // Estado de carga
            // Intenta obtener los datos del repositorio
            amphibiansUiState = try {
                AmphibiansUiState.Success(amphibiansRepository.getAmphibians())
            } catch (e: IOException) {       // Error de red
                AmphibiansUiState.Error
            } catch (e: HttpException) {     // Error HTTP (código 4xx o 5xx)
                AmphibiansUiState.Error
            }
        }
    }

    /**
     * Fábrica para crear [AmphibiansViewModel]
     * Recibe el repositorio desde el contenedor de la app (inyección de dependencias)
     */
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                // Obtiene la aplicación para acceder al contenedor de dependencias
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as AmphibiansApplication)
                // Obtiene el repositorio desde el contenedor
                val amphibiansRepository = application.container.amphibiansRepository
                // Crea la instancia del ViewModel con su repositorio
                AmphibiansViewModel(amphibiansRepository = amphibiansRepository)
            }
        }
    }
}

