package com.upchiapas.kahu.core.hardware.location.domain.usecase

import com.upchiapas.kahu.core.hardware.location.domain.model.DistanceResult
import com.upchiapas.kahu.core.hardware.location.domain.model.GeoPoint
import com.upchiapas.kahu.core.hardware.location.domain.repository.LocationRepository
import java.util.Locale
import javax.inject.Inject
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class CalculateClinicDistanceUseCase @Inject constructor(
    private val repository: LocationRepository
) {
    fun hasPermission(): Boolean = repository.hasLocationPermission()

    suspend operator fun invoke(clinicPoint: GeoPoint): DistanceResult? {
        val userPoint = repository.getLastKnownLocation() ?: return null
        val km = haversineKm(userPoint, clinicPoint)
        val formatted = String.format(Locale.US, "A %.1f km de ti", km)
        return DistanceResult(distanceKm = km, formattedText = formatted)
    }

    private fun haversineKm(a: GeoPoint, b: GeoPoint): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(b.latitude - a.latitude)
        val dLon = Math.toRadians(b.longitude - a.longitude)
        val lat1 = Math.toRadians(a.latitude)
        val lat2 = Math.toRadians(b.latitude)
        val h = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
        return 2 * earthRadiusKm * atan2(sqrt(h), sqrt(1 - h))
    }
}
