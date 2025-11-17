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

package com.example.amphibians.model

// Importa la anotación @SerialName que permite mapear nombres de claves JSON
// a nombres de variables distintos dentro del data class.
import kotlinx.serialization.SerialName
// Importa la anotación @Serializable, necesaria para que kotlinx.serialization
// pueda convertir automáticamente JSON ↔ objetos Kotlin.
import kotlinx.serialization.Serializable

/**
 * Clase de datos que define un objeto 'Amphibian'.
 * Representa cada ítem de anfibio que devuelve la API.
 * Incluye: nombre, tipo, descripción y la URL de la imagen.
 */
@Serializable  // Indica que esta clase puede ser serializada/deserializada desde JSON.
data class Amphibian(
    // Nombre del anfibio.
    val name: String,

    // Tipo del anfibio (por ejemplo: salamandra, rana).
    val type: String,

    // Descripción del anfibio.
    val description: String,

    // Mapea la clave JSON "img_src" a la propiedad Kotlin "imgSrc".
    // Esto es necesario porque JSON y Kotlin tienen nombres distintos.
    @SerialName("img_src") val imgSrc: String
)

/*
RELACIÓN DEL DATA CLASS CON EL RESTO DE LA APP

1. La API devuelve una lista de objetos JSON donde cada objeto representa un anfibio.
   Ejemplo del JSON:
   {
       "name": "Great Basin Spadefoot",
       "type": "Toad",
       "description": "A small toad...",
       "img_src": "https://example.com/image.png"
   }

2. Gracias a @Serializable, kotlinx.serialization convierte este JSON en un objeto Amphibian.
   - Retrofit + el converter de kotlinx.serialization hacen este proceso automático.

3. El servicio AmphibiansApiService usa este modelo como tipo de retorno:
       suspend fun getAmphibians(): List<Amphibian>

4. El repositorio AmphibiansRepository obtiene estos objetos y se los pasa al ViewModel.

5. El ViewModel expone estos objetos en AmphibiansUiState.Success.

6. Finalmente, la UI (Compose) recibe y muestra la información:
   - name → en un Text()
   - type → en otro Text()
   - description → en un Text()
   - imgSrc → se usa en Coil para mostrar la imagen

En resumen:
JSON → (kotlinx.serialization) → Amphibian → API Service → Repository → ViewModel → UI
*/

