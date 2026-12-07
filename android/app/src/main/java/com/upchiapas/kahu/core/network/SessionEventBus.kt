package com.upchiapas.kahu.core.network

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Bus global de eventos de sesión: cuando un endpoint protegido devuelve HTTP 401,
 * el interceptor emite el evento para limpiar la sesión y regresar automáticamente al Login.
 */
@Singleton
class SessionEventBus @Inject constructor() {

    private val _unauthorizedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val unauthorizedEvents: SharedFlow<Unit> = _unauthorizedEvents.asSharedFlow()

    fun notifyUnauthorized() {
        _unauthorizedEvents.tryEmit(Unit)
    }
}
