package com.upchiapas.kahu.features.appointments.domain.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Genera fechas reales de la clínica en formato ISO (yyyy-MM-dd) compatibles con minSdk 24,
 * excluyendo domingos porque la clínica opera de lunes a sábado.
 */
object ClinicDateProvider {

    fun upcomingOpenDates(count: Int = 7): List<String> {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val calendar = Calendar.getInstance()
        val result = mutableListOf<String>()
        while (result.size < count) {
            if (calendar.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
                result.add(formatter.format(calendar.time))
            }
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        return result
    }
}
