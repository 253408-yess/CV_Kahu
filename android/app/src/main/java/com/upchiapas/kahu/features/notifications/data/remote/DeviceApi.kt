package com.upchiapas.kahu.features.notifications.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Query

@Serializable
data class RegisterDeviceDto(
    val fcmToken: String,
    val platform: String = "ANDROID"
)

@Serializable
data class DeviceDto(
    val id: Long,
    val platform: String,
    val updatedAt: String
)

interface DeviceApi {

    // Al iniciar sesión: la API liga este teléfono (token de FCM) con el usuario.
    @POST("api/v1/devices")
    suspend fun register(@Body body: RegisterDeviceDto): DeviceDto

    // Al cerrar sesión: la API deja de enviarle avisos a este teléfono.
    @DELETE("api/v1/devices")
    suspend fun unregister(@Query("token") token: String)
}
