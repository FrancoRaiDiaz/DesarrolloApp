package com.example.sqlite.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sqlite.data.local.entity.PeajeEntity
import com.example.sqlite.data.local.entity.TrasladoEntity
import com.example.sqlite.data.repositorio.RepositorioTrasladoImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TrasladoViewModel(
    private val repositorio: RepositorioTrasladoImpl
) : ViewModel() {

    // Estado reactivo que la interfaz observa para actualizar la lista automáticamente
    private val _listaTraslados = MutableStateFlow<List<TrasladoEntity>>(emptyList())
    val listaTraslados: StateFlow<List<TrasladoEntity>> = _listaTraslados.asStateFlow()

    // Mensaje de error de la base de datos local (null si todo está bien)
    private val _errorMensaje = MutableStateFlow<String?>(null)
    val errorMensaje: StateFlow<String?> = _errorMensaje.asStateFlow()

    // Carga inicial o actualización de los datos desde SQLite
    fun cargarTraslados() {
        viewModelScope.launch {
            try {
                _listaTraslados.value = repositorio.obtenerTodosLosTraslados()
            } catch (e: Exception) {
                _errorMensaje.value = "Error al leer los traslados: ${e.localizedMessage}"
            }
        }
    }

    // Registra un nuevo viaje en la base de datos local
    fun iniciarTraslado(
        vehiculoId: Int,
        destino: String,
        kmInicio: Double,
        latitud: Double?,
        longitud: Double?
    ) {
        viewModelScope.launch {
            try {
                val traslado = TrasladoEntity(
                    vehiculoId = vehiculoId,
                    destino = destino,
                    kmInicio = kmInicio,
                    latitudInicio = latitud,
                    longitudInicio = longitud,
                    timestampInicio = System.currentTimeMillis().toString()
                )
                repositorio.guardarInicioTraslado(traslado)
                cargarTraslados()
            } catch (e: Exception) {
                _errorMensaje.value = "Error al iniciar el traslado: ${e.localizedMessage}"
            }
        }
    }

    // Actualiza el viaje con el odómetro final, las observaciones y guarda los peajes asociados
    fun finalizarTraslado(
        traslado: TrasladoEntity,
        kmFin: Double,
        listaPeajes: List<Double>,
        observaciones: String? = null
    ) {
        viewModelScope.launch {
            try {
                val trasladoActualizado = traslado.copy(
                    kmFin = kmFin,
                    timestampFin = System.currentTimeMillis().toString(),
                    observaciones = observaciones
                )

                val peajesEntities = listaPeajes.map { monto ->
                    PeajeEntity(trasladoId = traslado.id, monto = monto)
                }

                repositorio.finalizarTraslado(trasladoActualizado, peajesEntities)
                cargarTraslados()
            } catch (e: Exception) {
                _errorMensaje.value = "Error al finalizar el traslado: ${e.localizedMessage}"
            }
        }
    }

    // Elimina un viaje específico de la base de datos local
    fun eliminarTraslado(traslado: TrasladoEntity) {
        viewModelScope.launch {
            try {
                repositorio.eliminarTraslado(traslado)
                cargarTraslados()
            } catch (e: Exception) {
                _errorMensaje.value = "Error al eliminar el traslado: ${e.localizedMessage}"
            }
        }
    }

    fun limpiarError() {
        _errorMensaje.value = null
    }
}
