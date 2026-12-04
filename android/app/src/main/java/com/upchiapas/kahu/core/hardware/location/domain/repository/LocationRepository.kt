package com.upchiapas.kahu.core.hardware.location.domain.repository

import com.upchiapas.kahu.core.hardware.location.domain.model.GeoPoint

interface LocationRepository {
    fun hasLocationPermission(): Boolean
    suspend fun getLastKnownLocation(): GeoPoint?
}
