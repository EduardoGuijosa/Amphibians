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

package com.example.amphibians

import android.app.Application
// Importa la clase base Application, que se ejecuta antes que cualquier Activity
// y sirve para inicializar objetos globales de la app.
import com.example.amphibians.data.AppContainer
// Interfaz que define qué dependencias ofrece el contenedor de la app.
import com.example.amphibians.data.DefaultAppContainer
// Implementación concreta del contenedor que crea las dependencias reales
// (por ejemplo: Retrofit, repositorios, servicios, etc.)

// Clase Application personalizada de la app.
// Se ejecuta cuando la app inicia y permanece viva mientras la app esté activa.
class AmphibiansApplication : Application() {

    /** Instancia de AppContainer usada por el resto de las clases para obtener dependencias */
    // lateinit: se inicializa después, en onCreate()
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()

        // Crea el contenedor real de dependencias y lo guarda para uso global.
        container = DefaultAppContainer()
    }
}

