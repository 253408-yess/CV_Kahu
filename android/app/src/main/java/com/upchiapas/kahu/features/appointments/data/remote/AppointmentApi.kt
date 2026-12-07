package com.upchiapas.kahu.features.appointments.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Contrato REST de citas, tal como lo expone el backend (ver Swagger).
 *
 * IMPORTANTE: todavía NO está conectado a la app. Las pantallas de Lali usan fechas de texto
 * ("Hoy, 15 Nov"), horas "10:00 AM" y mascotas con id de texto ("pet_luna"). La API usa
 * fechas yyyy-MM-dd, horas "10:00" y ids numéricos. Antes de conectarlo hay que cambiar eso
 * (ver docs/INTEGRACION_ANDROID.md).
 */

@Serializable
data class CreateAppointmentDto(val petId: Long, val date: String, val timeSlot: String, val reason: String)

@Serializable
data class UpdateAppointmentDto(val date: String, val timeSlot: String, val reason: String)

@Serializable
data class UpdateStatusDto(val status: String)

@Serializable
data class AppointmentDto(
    val id: Long,
    val petId: Long,
    val petName: String,
    val ownerId: Long,
    val ownerName: String,
    val date: String,
    val timeSlot: String,
    val reason: String,
    val status: String,
    val createdAt: String
)

@Serializable
data class SlotAvailabilityDto(val timeSlot: String, val available: Boolean)

@Serializable
data class AvailabilityDto(val date: String, val slots: List<SlotAvailabilityDto>)

interface AppointmentApi {

    @POST("api/v1/appointments")
    suspend fun create(@Body body: CreateAppointmentDto): AppointmentDto

    @GET("api/v1/appointments")
    suspend fun list(
        @Query("date") date: String?,
        @Query("status") status: String?
    ): List<AppointmentDto>

    @GET("api/v1/appointments/availability")
    suspend fun availability(@Query("date") date: String): AvailabilityDto

    @GET("api/v1/appointments/{id}")
    suspend fun get(@Path("id") id: Long): AppointmentDto

    @PUT("api/v1/appointments/{id}")
    suspend fun update(@Path("id") id: Long, @Body body: UpdateAppointmentDto): AppointmentDto

    @PATCH("api/v1/appointments/{id}/status")
    suspend fun updateStatus(@Path("id") id: Long, @Body body: UpdateStatusDto): AppointmentDto
}
