package com.upchiapas.kahu.appointments

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import org.springframework.stereotype.Component

// Horario de la clínica. El backend es el dueño de esta lista, no Android.
@Component
class ClinicSchedule {
    val zone: ZoneId = ZoneId.of("America/Mexico_City")
    val slots: List<String> = listOf("09:00", "10:00", "11:30", "13:00", "15:00", "16:30", "17:30")

    // El seed de la clínica dice "Lun a Sáb", por eso el domingo no hay citas.
    val closedDays: Set<DayOfWeek> = setOf(DayOfWeek.SUNDAY)

    fun today(): LocalDate = LocalDate.now(zone)
    fun now(): LocalTime = LocalTime.now(zone)
}
