package com.example.sqlite


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sqlite.data.local.base_datos.BaseDatosApp
import com.example.sqlite.ui.screen.PantallaAvisosApi
import com.example.sqlite.ui.screen.PantallaFinalizarTraslado
import com.example.sqlite.ui.screen.PantallaInicioTraslado
import com.example.sqlite.ui.screen.PantallaPrincipal
import com.example.sqlite.ui.screen.PantallaTrasladoEnCurso
import com.example.sqlite.ui.viewmodel.PostViewModel
import com.example.sqlite.ui.viewmodel.PostViewModelFactory
import com.example.sqlite.ui.viewmodel.TrasladoViewModel
import com.example.sqlite.ui.viewmodel.TrasladoViewModelFactory
import com.example.sqlite.data.local.entity.TrasladoEntity
import com.example.sqlite.data.repositorio.RepositorioTrasladoImpl
import com.example.sqlite.data.repositorio.TrasladoRemotoRepository
import com.example.sqlite.ui.screen.PantallaTrasladosServidor


class MainActivity : ComponentActivity() {

    private lateinit var trasladoViewModel: TrasladoViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = BaseDatosApp.obtenerInstancia(applicationContext)
        val repositorio = RepositorioTrasladoImpl(db.trasladoDao(), db.peajeDaoo())
        val factory = TrasladoViewModelFactory(repositorio, TrasladoRemotoRepository())
        trasladoViewModel = ViewModelProvider(this, factory)[TrasladoViewModel::class.java]

        setContent {
            // Se carga una sola vez, no en cada recomposición
            LaunchedEffect(Unit) {
                trasladoViewModel.cargarTraslados()
            }

            var pantallaActual by remember { mutableStateOf("principal") }
            var trasladoSeleccionado by remember { mutableStateOf<TrasladoEntity?>(null) }

            when (pantallaActual) {
                "principal" -> {
                    PantallaPrincipal(
                        viewModel = trasladoViewModel,
                        onNuevoTraslado = { pantallaActual = "iniciar" },
                        onVerEnCurso = { traslado ->
                            trasladoSeleccionado = traslado
                            pantallaActual = "en_curso"
                        },
                        onFinalizarTraslado = { traslado ->
                            trasladoSeleccionado = traslado
                            pantallaActual = "finalizar"
                        },
                        onVerAvisos = { pantallaActual = "avisos" }
                    )
                }
                "iniciar" -> {
                    PantallaInicioTraslado(
                        viewModel = trasladoViewModel,
                        onVolver = { pantallaActual = "principal" }
                    )
                }
                "en_curso" -> {
                    trasladoSeleccionado?.let { traslado ->
                        PantallaTrasladoEnCurso(
                            traslado = traslado,
                            onIrAFinalizar = { pantallaActual = "finalizar" },
                            onVolver = { pantallaActual = "principal" }
                        )
                    }
                }
                "finalizar" -> {
                    trasladoSeleccionado?.let { traslado ->
                        PantallaFinalizarTraslado(
                            viewModel = trasladoViewModel,
                            traslado = traslado,
                            onVolver = { pantallaActual = "principal" }
                        )
                    }
                }
                "avisos" -> {
                    val postViewModel: PostViewModel = viewModel(factory = PostViewModelFactory())
                    PantallaAvisosApi(
                        viewModel = postViewModel,
                        onVolver = { pantallaActual = "principal" },
                        onVerServidor = { pantallaActual = "servidor" }
                    )
                }
                "servidor" -> {
                    PantallaTrasladosServidor(
                        viewModel = trasladoViewModel,
                        onVolver = { pantallaActual = "avisos" }
                    )
                }
            }
        }
    }
}