package com.example.sqlite.data.repositorio

import com.example.sqlite.data.model.Post
import com.example.sqlite.data.remote.ApiService
import com.example.sqlite.data.remote.RetrofitInstance

class PostRepository(
    private val api: ApiService = RetrofitInstance.api
) {
    suspend fun getPosts(): List<Post> = api.getPosts()

    suspend fun crearPost(post: Post): Post = api.crearPost(post)
}
