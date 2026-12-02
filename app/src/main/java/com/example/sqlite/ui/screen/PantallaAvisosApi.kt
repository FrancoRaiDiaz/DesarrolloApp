package com.example.sqlite.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sqlite.data.model.Post
import com.example.sqlite.ui.viewmodel.PostViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAvisosApi(
    viewModel: PostViewModel,
    onVolver: () -> Unit,
    onVerServidor: () -> Unit = {}
) {
    val posts by viewModel.postList.collectAsState()
    val error by viewModel.errorMensaje.collectAsState()
    val envioExitoso by viewModel.envioExitoso.collectAsState()

    var titulo by remember { mutableStateOf("") }
    var cuerpo by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.fetchPosts()
    }

    // Al enviarse con éxito, se limpia el formulario
    LaunchedEffect(envioExitoso) {
        if (envioExitoso == true) {
            titulo = ""
            cuerpo = ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Avisos de Ruta (API REST)") },
                actions = {
                    TextButton(onClick = onVolver) { Text("Volver") }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedButton(
                onClick = onVerServidor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ver traslados guardados en el servidor")
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Formulario para crear un aviso (POST)
            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Título del aviso") },
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = cuerpo,
                onValueChange = { cuerpo = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Detalle") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    viewModel.enviarPost(
                        Post(userId = 1, title = titulo.trim(), body = cuerpo.trim())
                    )
                },
                enabled = titulo.isNotBlank() && cuerpo.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enviar aviso")
            }

            if (envioExitoso == true) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Aviso enviado correctamente", color = MaterialTheme.colorScheme.primary)
            }

            error?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(posts) { post ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Título: ${post.title}", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(post.body, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
