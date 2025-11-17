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

package com.example.amphibians.data

// Importa la interfaz del servicio Retrofit que define los endpoints de la API.
import com.example.amphibians.network.AmphibiansApiService
// Importa el convertidor de Retrofit para usar kotlinx.serialization como parser de JSON.
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
// Importa la configuración JSON de kotlinx.serialization.
import kotlinx.serialization.json.Json
// Importa utilidades de OkHttp para manejar MediaTypes, necesario para indicar "application/json".
import okhttp3.MediaType.Companion.toMediaType
// Importa la clase Retrofit que permitirá crear el cliente HTTP.
import retrofit2.Retrofit

/**
 * AppContainer: interfaz para un contenedor de dependencias a nivel de aplicación.
 * Aquí se declaran las dependencias que estarán disponibles para todo el proyecto.
 */
interface AppContainer {
    // Provee el repositorio que la UI y ViewModels usarán para obtener datos.
    val amphibiansRepository: AmphibiansRepository
}

/**
 * DefaultAppContainer:
 * Implementación concreta del contenedor de dependencias.
 * Aquí se crean las instancias reales de Retrofit, servicios y repositorios.
 *
 * Todos los objetos son inicializados con `lazy` para que:
 * - Se creen solo cuando se usan
 * - Se comparta una única instancia en toda la app (singleton implícito)
 */
class DefaultAppContainer : AppContainer {

    // URL base del servidor. Todas las llamadas de Retrofit empiezan desde aquí.
    private val BASE_URL = "https://android-kotlin-fun-mars-server.appspot.com/"

    /**
     * Crea la instancia de Retrofit.
     * Usa:
     * - Un convertidor JSON basado en kotlinx.serialization
     * - La URL base definida antes
     */
    private val retrofit: Retrofit = Retrofit.Builder()
        // Configura Retrofit para usar kotlinx.serialization como parser de JSON.
        .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
        // Define la URL base del servidor.
        .baseUrl(BASE_URL)
        // Construye la instancia de Retrofit.
        .build()

    /**
     * Servicio Retrofit que ejecuta las llamadas HTTP definidas en AmphibiansApiService.
     * Está inicializado con `lazy` para crear la instancia solo cuando sea necesario.
     */
    private val retrofitService: AmphibiansApiService by lazy {
        // Crea la implementación real de la interfaz de API.
        retrofit.create(AmphibiansApiService::class.java)
    }

    /**
     * Implementación del repositorio usando el servicio retrofit.
     * También se inicializa con `lazy` para crear una sola instancia en toda la app.
     */
    override val amphibiansRepository: AmphibiansRepository by lazy {
        // El repositorio recibe el servicio como dependencia.
        DefaultAmphibiansRepository(retrofitService)
    }
}


/*
CÓMO FUNCIONA ESTE CONTENEDOR DE DEPENDENCIAS Y SU RELACIÓN CON TODA LA APP

1. **AmphibiansApplication**
   - Crea una instancia de DefaultAppContainer en onCreate().
   - Ese container se mantiene vivo toda la app.
   - Cualquier clase puede acceder a él vía: application.container

2. **DefaultAppContainer**
   - Construye Retrofit.
   - Construye AmphibiansApiService.
   - Construye AmphibiansRepository que usa ese servicio.

3. **AmphibiansViewModel**
   - Obtiene el repository desde el AppContainer.
   - Llama repository.getAmphibians() dentro de coroutines.
   - Actualiza AmphibiansUiState con Loading, Success o Error.

4. **UI (HomeScreen)**
   - Observa el estado del ViewModel.
   - Según sea Loading / Success / Error, muestra:
        - Imagen de carga
        - Lista de anfibios
        - Mensaje de error

5. **Flujo completo:**
   HomeScreen → ViewModel → Repository → Retrofit → API
   API → Retrofit → Repository → ViewModel → HomeScreen

Este contenedor es la pieza crucial que evita que el ViewModel tenga que crear
Retrofit o servicios manualmente. Esto cumple el principio de "Inversión de Dependencias"
permitiendo un código limpio, fácil de probar y fácil de mantener.
*/

