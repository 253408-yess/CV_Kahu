package com.upchiapas.kahu.features.auth.data.datasources.remote.api

import com.upchiapas.kahu.features.auth.data.datasources.remote.models.AuthResponseDto
import com.upchiapas.kahu.features.auth.data.datasources.remote.models.LoginRequestDto
import com.upchiapas.kahu.features.auth.data.datasources.remote.models.RegisterRequestDto
import com.upchiapas.kahu.features.auth.data.datasources.remote.models.UserProfileDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {

    @POST("api/v1/auth/login")
    suspend fun login(@Body body: LoginRequestDto): AuthResponseDto

    @POST("api/v1/auth/register")
    suspend fun register(@Body body: RegisterRequestDto): AuthResponseDto

    @GET("api/v1/users/me")
    suspend fun me(): UserProfileDto
}
