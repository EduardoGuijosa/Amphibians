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

// Importa el modelo Amphibian, que es el tipo de dato que regresa la API.
import com.example.amphibians.model.Amphibian
// Importa la interfaz de Retrofit que permite hacer llamadas HTTP.
import com.example.amphibians.network.AmphibiansApiService

/**
 * Repository interface que define la fuente de datos.
 * Sirve como una capa intermedia entre la API (o base de datos) y el ViewModel.
 */
interface AmphibiansRepository {

    /**
     * Método que debe devolver una lista de anfibios desde la fuente de datos.
     * Es suspend porque la operación es asíncrona (llamada de red).
     */
    suspend fun getAmphibians(): List<Amphibian>
}

/**
 * Implementación del repositorio que obtiene los datos desde la red.
 * Usa AmphibiansApiService (Retrofit) como fuente de datos real.
 */
class DefaultAmphibiansRepository(
    // Inyección del servicio de Retrofit. Así la clase no lo crea, solo lo recibe.
    private val amphibiansApiService: AmphibiansApiService
) : AmphibiansRepository {

    /**
     * Implementación del método del repositorio.
     * Simplemente delega la llamada a Retrofit.
     */
    override suspend fun getAmphibians(): List<Amphibian> =
        amphibiansApiService.getAmphibians()
}
/*
RELACIÓN DEL REPOSITORY CON LA ARQUITECTURA:

1. AmphibiansApiService (Retrofit) es el que realmente hace la llamada HTTP.
   - getAmphibians() → trae el JSON desde la API.

2. DefaultAmphibiansRepository envuelve esa llamada:
   - Se encarga de ofrecer los datos a la capa superior sin que esta
     necesite saber cómo funciona Retrofit.

3. El AppContainer (o DI container) crea una instancia de este repository
   y se la pasa al ViewModel.

4. El ViewModel llama:
       repository.getAmphibians()
   para obtener la lista y actualizar el AmphibiansUiState.

5. La UI (HomeScreen) observa ese estado y muestra:
   - Pantalla de carga
   - Lista de anfibios
   - Error si algo falla

En resumen:
Retrofit → Repository → ViewModel → UI

El repositorio actúa como un "puente" entre la red y el ViewModel,
manteniendo la app organizada y permitiendo cambiar la fuente de datos
en el futuro (base de datos local, caché, etc.) sin modificar la UI.
*/
