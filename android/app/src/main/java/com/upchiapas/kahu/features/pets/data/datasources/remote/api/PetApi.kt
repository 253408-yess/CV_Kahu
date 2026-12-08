package com.upchiapas.kahu.features.pets.data.datasources.remote.api

import com.upchiapas.kahu.features.pets.data.datasources.remote.models.CreatePetRequestDto
import com.upchiapas.kahu.features.pets.data.datasources.remote.models.PetResponseDto
import com.upchiapas.kahu.features.pets.data.datasources.remote.models.UpdatePetRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface PetApi {

    @GET("api/v1/pets")
    suspend fun list(@Query("query") query: String? = null): List<PetResponseDto>

    @POST("api/v1/pets")
    suspend fun create(@Body body: CreatePetRequestDto): PetResponseDto

    @PUT("api/v1/pets/{id}")
    suspend fun update(@Path("id") id: Long, @Body body: UpdatePetRequestDto): PetResponseDto

    @DELETE("api/v1/pets/{id}")
    suspend fun delete(@Path("id") id: Long): Response<Unit>
}
