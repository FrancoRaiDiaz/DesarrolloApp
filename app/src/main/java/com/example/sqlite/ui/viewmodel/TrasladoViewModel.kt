package com.example.sqlite.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sqlite.data.local.entity.PeajeEntity
import com.example.sqlite.data.local.entity.TrasladoEntity
import com.example.sqlite.data.model.TrasladoRemoto
import com.example.sqlite.data.model.aRemoto
import com.example.sqlite.data.repositorio.TrasladoRemotoRepository
import com.example.sqlite.data.repositorio.RepositorioTrasladoImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TrasladoViewModel(
    private val repositorio: RepositorioTrasladoImpl,
    // Microservicio Spring Boot. Si es null (ej. en pruebas) solo se usa Room.
    private val remoto: TrasladoRemotoRepository? = null
) : ViewModel() {

    // Traslados que están guardados en el servidor (persistencia remota)
    private val _trasladosServidor = MutableStateFlow<List<TrasladoRemoto>>(emptyList())
    val trasladosServidor: StateFlow<List<TrasladoRemoto>> = _trasladosServidor.asStateFlow()

    // Resultado de la última operación contra el servidor
    private val _mensajeSync = MutableStateFlow<String?>(null)
    val mensajeSync: StateFlow<String?> = _mensajeSync.asStateFlow()

    // Ejecuta una llamada al microservicio sin romper el guardado local si falla
    private suspend fun sincronizar(accion: String, bloque: suspend (TrasladoRemotoRepository) -> Unit) {
        val repo = remoto ?: return
        try {
            bloque(repo)
            _mensajeSync.value = "$accion: sincronizado con el servidor"
            cargarTrasladosServidor()
        } catch (e: Exception) {
            _mensajeSync.value = "$accion: guardado solo en el teléfono (${e.localizedMessage})"
        }
    }

    // GET: trae la lista guardada en el servidor
    fun cargarTrasladosServidor() {
        val repo = remoto ?: return
        viewModelScope.launch {
            try {
                _trasladosServidor.value = repo.listar()
            } catch (e: Exception) {
                _mensajeSync.value = "No se pudo leer el servidor: ${e.localizedMessage}"
            }
        }
    }

    // DELETE directo en el servidor (desde la pantalla del servidor)
    fun eliminarEnServidor(id: Long) {
        val repo = remoto ?: return
        viewModelScope.launch {
            try {
                repo.eliminar(id)
                _mensajeSync.value = "Traslado $id eliminado del servidor"
                cargarTrasladosServidor()
            } catch (e: Exception) {
                _mensajeSync.value = "No se pudo eliminar: ${e.localizedMessage}"
            }
        }
    }

    fun limpiarMensajeSync() {
        _mensajeSync.value = null
    }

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
                val idLocal = repositorio.guardarInicioTraslado(traslado)
                cargarTraslados()
                // POST al microservicio con el id que asignó Room
                sincronizar("Inicio") { it.crear(traslado.copy(id = idLocal).aRemoto()) }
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
                // PUT al microservicio con el km final y el total de peajes
                sincronizar("Cierre") {
                    it.actualizar(trasladoActualizado.aRemoto(totalPeajes = listaPeajes.sum()))
                }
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
                // DELETE en el microservicio
                sincronizar("Eliminación") { it.eliminar(traslado.id) }
            } catch (e: Exception) {
                _errorMensaje.value = "Error al eliminar el traslado: ${e.localizedMessage}"
            }
        }
    }

    fun limpiarError() {
        _errorMensaje.value = null
    }
}
