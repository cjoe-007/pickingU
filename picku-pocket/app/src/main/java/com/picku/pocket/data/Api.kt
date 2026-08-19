package com.picku.pocket.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface Api {

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @GET("api/pickeador/pedidos")
    suspend fun pedidos(): List<PickeadorPedido>

    @GET("api/pickeador/pedidos/{id}/items")
    suspend fun items(@Path("id") pedidoId: Long): List<WizardItem>

    @POST("api/pickeador/pick")
    suspend fun pick(@Body body: PickRequest): PickResultado

    @POST("api/pickeador/faltante")
    suspend fun faltante(@Body body: FaltanteRequest): PickResultado
}
