package com.upchiapas.kahu.features.medicalrecords.data.datasources.remote.api

import com.upchiapas.kahu.features.medicalrecords.data.datasources.remote.models.CreateMedicalRecordRequestDto
import com.upchiapas.kahu.features.medicalrecords.data.datasources.remote.models.MedicalRecordResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface MedicalRecordApi {

    @GET("api/v1/pets/{petId}/medical-records")
    suspend fun listByPet(
        @Path("petId") petId: Long,
        @Query("type") type: String? = null
    ): List<MedicalRecordResponseDto>

    @POST("api/v1/pets/{petId}/medical-records")
    suspend fun create(
        @Path("petId") petId: Long,
        @Body body: CreateMedicalRecordRequestDto
    ): MedicalRecordResponseDto
}
