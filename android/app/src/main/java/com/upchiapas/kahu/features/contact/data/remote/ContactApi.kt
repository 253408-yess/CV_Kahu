package com.upchiapas.kahu.features.contact.data.remote

import com.upchiapas.kahu.features.contact.data.remote.dto.ClinicInfoDto
import com.upchiapas.kahu.features.contact.data.remote.dto.ContactRequestDto
import com.upchiapas.kahu.features.contact.data.remote.dto.ContactSentDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ContactApi {

    @GET("api/v1/contact")
    suspend fun getClinicInfo(): ClinicInfoDto

    @POST("api/v1/contact")
    suspend fun sendMessage(@Body body: ContactRequestDto): ContactSentDto
}
