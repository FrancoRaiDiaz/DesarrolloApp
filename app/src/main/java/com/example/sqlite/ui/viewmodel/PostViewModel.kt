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
}
