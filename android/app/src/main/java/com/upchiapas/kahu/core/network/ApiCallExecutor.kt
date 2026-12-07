package com.upchiapas.kahu.core.network

import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException

/**
 * Ejecuta una llamada de Retrofit y traduce cualquier fallo a [ApiException],
 * que ya trae un mensaje listo para mostrar en pantalla.
 *
 * - Error HTTP (400, 401, 403, 404, 409...): usa el "message" que manda la API.
 * - Sin red o servidor apagado: mensaje de conexión.
 */
@Singleton
class ApiCallExecutor @Inject constructor(
    private val json: Json
) {
    suspend fun <T> execute(block: suspend () -> T): T =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            throw e.toApiException()
        } catch (e: IOException) {
            throw ApiException(null, "No hay conexión con el servidor. Revisa tu red e inténtalo de nuevo")
        } catch (e: SerializationException) {
            throw ApiException(null, "La respuesta del servidor no se pudo leer")
        }

    private fun HttpException.toApiException(): ApiException {
        val body = runCatching { response()?.errorBody()?.string() }.getOrNull()
        val serverMessage = body
            ?.takeIf { it.isNotBlank() }
            ?.let { runCatching { json.decodeFromString<ApiErrorBody>(it).message }.getOrNull() }
            ?.takeIf { it.isNotBlank() }
        return ApiException(code(), serverMessage ?: defaultMessage(code()))
    }

    private fun defaultMessage(code: Int): String = when (code) {
        401 -> "Tu sesión no es válida. Inicia sesión de nuevo"
        403 -> "No tienes permiso para hacer esto"
        404 -> "No se encontró lo que buscabas"
        in 500..599 -> "El servidor tuvo un problema. Inténtalo más tarde"
        else -> "No se pudo completar la solicitud"
    }
}
