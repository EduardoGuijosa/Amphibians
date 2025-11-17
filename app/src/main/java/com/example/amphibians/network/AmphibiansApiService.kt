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

package com.example.amphibians.network

// Importa la clase Amphibian, que representa el modelo de datos
// que recibiremos desde la API en formato JSON.
import com.example.amphibians.model.Amphibian
// Importa la anotación @GET de Retrofit, que permite declarar
// solicitudes HTTP GET en una interfaz.
import retrofit2.http.GET

// Interfaz que define el servicio de red para obtener datos de anfibios.
// Retrofit genera automáticamente la implementación real en tiempo de ejecución.
interface AmphibiansApiService {
    // Indica que esta función hará una solicitud GET al endpoint "amphibians".
    // Es suspend porque se ejecuta dentro de una corrutina.
    @GET("amphibians")
    suspend fun getAmphibians(): List<Amphibian>
    // Esta función devuelve una lista de objetos Amphibian analizados desde JSON.
}
/*
EXPLICACIÓN GENERAL DEL FLUJO DEL API SERVICE

1. AmphibiansApiService es una interfaz que describe qué endpoints usa la app.
   - Aquí solo hay un endpoint: GET /amphibians

2. Retrofit usa esta interfaz para generar automáticamente una implementación.
   - Esto se hace en DefaultAppContainer(), donde se construye Retrofit.

3. El repositorio AmphibiansRepository usa AmphibiansApiService para obtener datos:
      amphibiansApiService.getAmphibians()

4. El ViewModel (AmphibiansViewModel) llama al repositorio.
   - El ViewModel transforma el resultado en un AmphibiansUiState:
        Success, Error o Loading

5. La UI (pantallas Compose) observa AmphibiansUiState.
   - Cuando el estado es Success, obtiene la lista de anfibios desde el ViewModel.
   - Cuando es Error, muestra un mensaje.
   - Cuando es Loading, muestra un indicador de carga.

En resumen:
API Service → Repository → ViewModel → UI

Retrofit convierte las respuestas JSON en objetos Amphibian,
el repositorio las entrega, el ViewModel decide cómo presentarlas,
y la UI simplemente las muestra.
*/


