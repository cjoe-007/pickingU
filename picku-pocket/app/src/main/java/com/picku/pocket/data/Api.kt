package com.picku.pocket.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface Api {

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    // Picking por escaneo (la sede sale de la línea; no usa X-Sede-Id).
    @POST("api/pickeador/linea")
    suspend fun escanearLinea(@Body body: LineaScanRequest): LineaScan

    @POST("api/pickeador/factura")
    suspend fun escanearFactura(@Body body: FacturaScanRequest): WizardResponse

    @GET("api/pickeador/pedido/{id}")
    suspend fun items(@Path("id") pedidoId: Long): WizardResponse

    @POST("api/pickeador/pick")
    suspend fun pick(@Body body: PickRequest): PickResultado

    @POST("api/pickeador/faltante")
    suspend fun faltante(@Body body: FaltanteRequest): PickResultado

    @POST("api/pickeador/deshacer")
    suspend fun deshacer(@Body body: DeshacerRequest): PickResultado
}
