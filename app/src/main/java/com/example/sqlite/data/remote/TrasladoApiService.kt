package com.example.sqlite.data.remote

import com.example.sqlite.data.model.TrasladoRemoto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Endpoints de NUESTRO microservicio Spring Boot (TrasladoController)
interface TrasladoApiService {
    @GET("api/traslados")
    suspend fun listar(): List<TrasladoRemoto>

    @GET("api/traslados/{id}")
    suspend fun obtener(@Path("id") id: Long): TrasladoRemoto

    @POST("api/traslados")
    suspend fun crear(@Body traslado: TrasladoRemoto): TrasladoRemoto

    @PUT("api/traslados/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body traslado: TrasladoRemoto): TrasladoRemoto

    @DELETE("api/traslados/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}
