package com.upchiapas.kahu.core.network

/**
 * Error traducido para la capa de presentación (código HTTP, mensaje y errores por campo).
 * Listo para conectarse con Retrofit cuando se integre la API REST en AWS.
 */
class ApiException(
    val code: Int?,
    override val message: String,
    val fieldErrors: Map<String, String> = emptyMap()
) : Exception(message) {
    val isUnauthorized: Boolean get() = code == 401
    val isNotFound: Boolean get() = code == 404
}
