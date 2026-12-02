package com.example.sqlite.data.repositorio

import com.example.sqlite.data.model.TrasladoRemoto
import com.example.sqlite.data.remote.BackendInstance
import com.example.sqlite.data.remote.TrasladoApiService

class TrasladoRemotoRepository(
    private val api: TrasladoApiService = BackendInstance.api
) {
    suspend fun listar(): List<TrasladoRemoto> = api.listar()

    suspend fun crear(traslado: TrasladoRemoto): TrasladoRemoto = api.crear(traslado)

    suspend fun actualizar(traslado: TrasladoRemoto): TrasladoRemoto =
        api.actualizar(traslado.id, traslado)

    suspend fun eliminar(id: Long) {
        val respuesta = api.eliminar(id)
        // 404 = ya no existía en el servidor: para nosotros es igual de bueno
        if (!respuesta.isSuccessful && respuesta.code() != 404) {
            throw RuntimeException("El servidor respondió ${respuesta.code()}")
        }
    }
}
