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

// Para mostrar imágenes en Compose
import androidx.compose.foundation.Image
// Contenedores verticales y elementos de layout
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
// Lista perezosa (carga bajo demanda)
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
// Bordes redondeados para tarjetas
import androidx.compose.foundation.shape.RoundedCornerShape
// Material Design 3: botones, tarjetas, textos, temas
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
// Para declarar funciones Compose
import androidx.compose.runtime.Composable
// Alineación de elementos
import androidx.compose.ui.Alignment
// Control de modificadores (tamaño, padding, estilos)
import androidx.compose.ui.Modifier
// Ajuste de imágenes
import androidx.compose.ui.layout.ContentScale
// Para obtener contexto actual
import androidx.compose.ui.platform.LocalContext
// Para dimensiones definidas en resources
import androidx.compose.ui.res.dimensionResource
// Para cargar imágenes de recursos locales
import androidx.compose.ui.res.painterResource
// Para strings definidos en resources
import androidx.compose.ui.res.stringResource
// Estilo del texto
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
// Herramientas para previsualización en Android Studio
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
// Coil: carga de imágenes desde URL
import coil.compose.AsyncImage
import coil.request.ImageRequest
// Recursos del proyecto (imágenes y strings)
import com.example.amphibians.R
// Modelo de datos de anfibio
import com.example.amphibians.model.Amphibian
// Tema de la app
import com.example.amphibians.ui.theme.AmphibiansTheme


// ---- PANTALLA PRINCIPAL ----
@Composable
fun HomeScreen(
    amphibiansUiState: AmphibiansUiState, // Estado que viene del ViewModel
    retryAction: () -> Unit,              // Acción para reintentar carga
    modifier: Modifier = Modifier,        // Modificador opcional
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    // Decide qué UI mostrar según el estado actual
    when (amphibiansUiState) {
        is AmphibiansUiState.Loading -> LoadingScreen(modifier.size(200.dp))

        is AmphibiansUiState.Success ->
            AmphibiansListScreen(
                amphibians = amphibiansUiState.amphibians, // Lista recibida del ViewModel
                modifier = modifier
                    .padding(
                        start = dimensionResource(R.dimen.padding_medium),
                        top = dimensionResource(R.dimen.padding_medium),
                        end = dimensionResource(R.dimen.padding_medium)
                    ),
                contentPadding = contentPadding
            )

        else -> ErrorScreen(retryAction, modifier) // Error → muestra botón para reintentar
    }
}

/**
 * Pantalla que muestra la imagen de "cargando".
 */
@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.loading_img),
        contentDescription = stringResource(R.string.loading),
        modifier = modifier
    )
}

/**
 * Pantalla con mensaje de error y botón para intentar otra vez.
 */
@Composable
fun ErrorScreen(retryAction: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.loading_failed))
        Button(onClick = retryAction) {
            Text(stringResource(R.string.retry))
        }
    }
}

// ---- TARJETA DE UN SOLO ANFIBIO ----

@Composable
fun AmphibianCard(amphibian: Amphibian, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            // Título con nombre y tipo del anfibio
            Text(
                text = stringResource(R.string.amphibian_title, amphibian.name, amphibian.type),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_medium)),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Start
            )

            // Imagen cargada desde Internet con Coil
            AsyncImage(
                modifier = Modifier.fillMaxWidth(),
                model = ImageRequest.Builder(context = LocalContext.current)
                    .data(amphibian.imgSrc) // URL de la imagen
                    .crossfade(true)        // Animación de fundido
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.FillWidth, // Ajusta al ancho del card
                error = painterResource(id = R.drawable.ic_broken_image), // Imagen si falla
                placeholder = painterResource(id = R.drawable.loading_img) // Mientras carga
            )

            // Descripción larga del anfibio
            Text(
                text = amphibian.description,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Justify,
                modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))
            )
        }
    }
}

// ---- LISTA COMPLETA DE ANFIBIOS ----
@Composable
private fun AmphibiansListScreen(
    amphibians: List<Amphibian>, // Lista completa enviada por el ViewModel
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(24.dp) // Separación entre tarjetas
    ) {
        items(
            items = amphibians,
            key = { amphibian ->
                amphibian.name // Clave única para cada item
            }
        ) { amphibian ->
            // Renderiza cada tarjeta de anfibio
            AmphibianCard(amphibian = amphibian, modifier = Modifier.fillMaxSize())
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoadingScreenPreview() {
    AmphibiansTheme {
        LoadingScreen(
            Modifier
                .fillMaxSize()
                .size(200.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ErrorScreenPreview() {
    AmphibiansTheme {
        ErrorScreen({}, Modifier.fillMaxSize())
    }
}

@Preview(showBackground = true)
@Composable
fun AmphibiansListScreenPreview() {
    AmphibiansTheme {
        val mockData = List(10) {
            Amphibian(
                "Lorem Ipsum - $it",
                "$it",
                "Descripción de ejemplo muy larga para pruebas.",
                imgSrc = ""
            )
        }
        AmphibiansListScreen(mockData, Modifier.fillMaxSize())
    }
}
