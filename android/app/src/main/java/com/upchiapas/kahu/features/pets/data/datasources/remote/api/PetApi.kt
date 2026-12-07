package com.upchiapas.kahu.features.pets.data.datasources.remote.api

import com.upchiapas.kahu.features.pets.data.datasources.remote.models.CreatePetRequestDto
import com.upchiapas.kahu.features.pets.data.datasources.remote.models.PetResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface PetApi {

    @GET("api/v1/pets")
    suspend fun list(@Query("query") query: String? = null): List<PetResponseDto>

    @POST("api/v1/pets")
    suspend fun create(@Body body: CreatePetRequestDto): PetResponseDto
}
