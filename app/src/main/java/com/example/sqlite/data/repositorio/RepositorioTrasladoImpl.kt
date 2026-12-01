package com.example.sqlite.data.repositorio

import com.example.sqlite.data.local.dao.PeajeDao
import com.example.sqlite.data.local.entity.PeajeEntity
import com.example.sqlite.data.local.dao.TrasladoDao
import com.example.sqlite.data.local.entity.TrasladoEntity


class RepositorioTrasladoImpl(
    private val trasladoDao: TrasladoDao,
    private val peajeDao: PeajeDao
) {
    suspend fun guardarInicioTraslado(traslado: TrasladoEntity): Long {
        return trasladoDao.insertar(traslado)
    }

    suspend fun finalizarTraslado(traslado: TrasladoEntity, peajes: List<PeajeEntity>) {
        trasladoDao.actualizar(traslado)
        if (peajes.isNotEmpty()) {
            peajeDao.insertarLista(peajes)
        }
    }

    suspend fun eliminarTraslado(traslado: TrasladoEntity) {
        trasladoDao.eliminar(traslado)
    }

    suspend fun obtenerTodosLosTraslados(): List<TrasladoEntity> {
        return trasladoDao.obtenerTodos()
    }
}