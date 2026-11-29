package com.example.sqlite.data.remote

import com.example.sqlite.data.model.Post
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @GET("posts")
    suspend fun getPosts(): List<Post>

    @POST("posts")
    suspend fun crearPost(@Body post: Post): Post
}
