package com.example.sqlite.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object BackendInstance {
    // Emulador Android: 10.0.2.2 es el "localhost" de tu PC.
    // Celular físico: usa la IP de tu PC en la red WiFi, ej. "http://192.168.1.50:8080/"
    const val BASE_URL = "http://10.0.2.2:8080/"

    val api: TrasladoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TrasladoApiService::class.java)
    }
}
