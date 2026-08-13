package com.picku.pocket.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface Api {

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @GET("api/pesador/lineas")
    suspend fun lineasAsignadas(): List<LineaAsignada>

    @GET("api/pesador/lineas/{id}/picking")
    suspend fun picking(@Path("id") id: Long): List<PickingItem>

    @POST("api/pesador/pick")
    suspend fun pick(@Body body: PickRequest): PickResultado

    @GET("api/notificaciones")
    suspend fun notificaciones(@Query("soloNoLeidas") soloNoLeidas: Boolean = true): List<Notificacion>

    @POST("api/notificaciones/{id}/leida")
    suspend fun marcarLeida(@Path("id") id: Long): Response<Unit>
}
