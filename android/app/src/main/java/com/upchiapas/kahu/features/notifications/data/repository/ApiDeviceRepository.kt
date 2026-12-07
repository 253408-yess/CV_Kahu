package com.upchiapas.kahu.features.notifications.data.repository

import com.upchiapas.kahu.core.network.ApiCallExecutor
import com.upchiapas.kahu.features.notifications.data.remote.DeviceApi
import com.upchiapas.kahu.features.notifications.data.remote.RegisterDeviceDto
import com.upchiapas.kahu.features.notifications.domain.repository.DeviceRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiDeviceRepository @Inject constructor(
    private val api: DeviceApi,
    private val executor: ApiCallExecutor
) : DeviceRepository {

    override suspend fun register(fcmToken: String) {
        executor.execute { api.register(RegisterDeviceDto(fcmToken = fcmToken)) }
    }

    override suspend fun unregister(fcmToken: String) {
        executor.execute { api.unregister(fcmToken) }
    }
}
