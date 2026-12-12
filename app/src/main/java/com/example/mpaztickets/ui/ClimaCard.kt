package com.example.mpaztickets.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ClimaCard(viewModel: ClimaViewModel = viewModel()) {
    val clima by viewModel.clima.collectAsState()
    val error by viewModel.error.collectAsState()
    val climaActual = clima

    Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Clima en Santiago",
                style = MaterialTheme.typography.titleMedium
            )
            when {
                error -> Text("No se pudo cargar el clima")
                climaActual == null -> Text("Cargando...")
                else -> {
                    Text("Temperatura: ${climaActual.temperature} °C")
                    Text("Viento: ${climaActual.windspeed} km/h")
                }
            }
        }
    }
}