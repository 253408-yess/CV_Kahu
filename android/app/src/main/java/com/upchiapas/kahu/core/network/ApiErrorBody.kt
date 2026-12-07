package com.upchiapas.kahu.core.network

import kotlinx.serialization.Serializable

/** Formato de error de la API: {"status": 409, "message": "Ese horario ya está ocupado"}. */
@Serializable
data class ApiErrorBody(
    val status: Int = 0,
    val message: String = ""
)
