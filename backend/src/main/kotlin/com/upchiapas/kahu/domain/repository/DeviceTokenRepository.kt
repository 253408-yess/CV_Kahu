package com.upchiapas.kahu.domain.repository

import com.upchiapas.kahu.domain.entity.DeviceTokenEntity
import org.springframework.data.jpa.repository.JpaRepository

interface DeviceTokenRepository : JpaRepository<DeviceTokenEntity, Long> {
    fun findByUserId(userId: Long): List<DeviceTokenEntity>
    fun findByFcmToken(fcmToken: String): DeviceTokenEntity?
    fun deleteByFcmToken(fcmToken: String)
}
