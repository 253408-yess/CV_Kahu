package com.upchiapas.kahu.core.hardware.location.domain.model

data class GeoPoint(
    val latitude: Double,
    val longitude: Double
)

data class DistanceResult(
    val distanceKm: Double,
    val formattedText: String
)
