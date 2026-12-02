package com.example.sqlite.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sqlite.ui.viewmodel.TrasladoViewModel

// Muestra en tiempo real lo que hay en el microservicio (GET) y permite borrar (DELETE)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaTrasladosServidor(
    viewModel: TrasladoViewModel,
    onVolver: () -> Unit
) {
    val traslados by viewModel.trasladosServidor.collectAsState()
    val mensaje by viewModel.mensajeSync.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarTrasladosServidor()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Traslados en el servidor") },
                actions = { TextButton(onClick = onVolver) { Text("Volver") } }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Button(
                onClick = { viewModel.cargarTrasladosServidor() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Actualizar desde el servidor")
            }

            mensaje?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.primary)
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (traslados.isEmpty()) {
                Text("No hay traslados en el servidor (o no hay conexión).")
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(traslados) { t ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("#${t.id} → ${t.destino}", style = MaterialTheme.typography.titleMedium)
                            Text("Vehículo ${t.vehiculoId} · Km ${t.kmInicio} → ${t.kmFin ?: "en curso"}")
                            t.totalPeajes?.let { Text("Peajes: $it") }
                            t.observaciones?.let { Text("Obs: $it") }
                            TextButton(onClick = { viewModel.eliminarEnServidor(t.id) }) {
                                Text("Eliminar del servidor")
                            }
                        }
                    }
                }
            }
        }
    }
}
