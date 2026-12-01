package com.example.sqlite.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sqlite.data.model.Post
import com.example.sqlite.data.repositorio.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PostViewModel(
    private val repository: PostRepository = PostRepository()
) : ViewModel() {

    private val _postList = MutableStateFlow<List<Post>>(emptyList())
    val postList: StateFlow<List<Post>> = _postList.asStateFlow()

    private val _errorMensaje = MutableStateFlow<String?>(null)
    val errorMensaje: StateFlow<String?> = _errorMensaje.asStateFlow()

    // null = sin envío reciente, true = enviado, false = falló
    private val _envioExitoso = MutableStateFlow<Boolean?>(null)
    val envioExitoso: StateFlow<Boolean?> = _envioExitoso.asStateFlow()

    fun fetchPosts() {
        viewModelScope.launch {
            try {
                _errorMensaje.value = null
                _postList.value = repository.getPosts()
            } catch (e: Exception) {
                _errorMensaje.value = "Error al conectar con la API: ${e.localizedMessage}"
            }
        }
    }

    // POST: crea un aviso en la API y lo agrega arriba de la lista
    fun enviarPost(post: Post) {
        viewModelScope.launch {
            try {
                _errorMensaje.value = null
                _envioExitoso.value = null
                val creado = repository.crearPost(post)
                _postList.value = listOf(creado) + _postList.value
                _envioExitoso.value = true
            } catch (e: Exception) {
                _errorMensaje.value = "No se pudo enviar el aviso: ${e.localizedMessage}"
                _envioExitoso.value = false
            }
        }
    }

    fun limpiarEstadoEnvio() {
        _envioExitoso.value = null
    }
}
