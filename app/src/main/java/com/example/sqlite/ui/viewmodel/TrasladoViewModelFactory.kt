package com.example.sqlite.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.sqlite.data.repositorio.RepositorioTrasladoImpl
import com.example.sqlite.data.repositorio.TrasladoRemotoRepository

class TrasladoViewModelFactory(
    private val repositorio: RepositorioTrasladoImpl,
    private val remoto: TrasladoRemotoRepository? = null
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TrasladoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TrasladoViewModel(repositorio, remoto) as T
        }
        throw IllegalArgumentException("Clase ViewModel no encontrada")
    }
}
