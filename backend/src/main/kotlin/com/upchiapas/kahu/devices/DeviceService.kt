package com.upchiapas.kahu.devices

import com.upchiapas.kahu.common.CurrentUser
import com.upchiapas.kahu.domain.entity.DeviceTokenEntity
import com.upchiapas.kahu.domain.repository.DeviceTokenRepository
import com.upchiapas.kahu.domain.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class DeviceService(
    private val devices: DeviceTokenRepository,
    private val users: UserRepository
) {

    // Un token pertenece a un solo usuario: si el teléfono cambia de cuenta, el token se reasigna.
    @Transactional
    fun register(user: CurrentUser, request: RegisterDeviceRequest): DeviceResponse {
        val token = request.fcmToken!!.trim()
        val owner = users.findById(user.id).orElseThrow()
        val existing = devices.findByFcmToken(token)
        val saved = if (existing != null) {
            existing.user = owner
            existing.platform = request.platform ?: "ANDROID"
            devices.saveAndFlush(existing)
        } else {
            devices.saveAndFlush(
                DeviceTokenEntity(user = owner, fcmToken = token, platform = request.platform ?: "ANDROID")
            )
        }
        return DeviceResponse(id = saved.id!!, platform = saved.platform, updatedAt = saved.updatedAt)
    }

    // Se llama al cerrar sesión. Si el token no existe o es de otro usuario no pasa nada.
    @Transactional
    fun unregister(user: CurrentUser, fcmToken: String) {
        val existing = devices.findByFcmToken(fcmToken.trim()) ?: return
        if (existing.user.id == user.id) {
            devices.delete(existing)
        }
    }
}
