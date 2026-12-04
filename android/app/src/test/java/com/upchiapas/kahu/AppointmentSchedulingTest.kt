package com.upchiapas.kahu

import com.upchiapas.kahu.features.appointments.data.repository.InMemoryAppointmentRepository
import com.upchiapas.kahu.features.appointments.domain.model.AppointmentStatus
import com.upchiapas.kahu.features.appointments.domain.usecase.CreateAppointmentUseCase
import com.upchiapas.kahu.features.appointments.domain.usecase.GetAvailableSlotsUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppointmentSchedulingTest {

    @Test
    fun occupiedSlotIsExcludedFromAvailableSlots() = runBlocking {
        val repo = InMemoryAppointmentRepository()
        val getSlots = GetAvailableSlotsUseCase(repo)

        val freeSlots = getSlots("Hoy, 15 Nov")
        assertFalse("10:00 AM ya está ocupado", freeSlots.contains("10:00 AM"))
        assertFalse("11:30 AM ya está ocupado", freeSlots.contains("11:30 AM"))
        assertTrue("09:00 AM debe estar libre", freeSlots.contains("09:00 AM"))
    }

    @Test
    fun creatingAppointmentPreventsDoubleBooking() = runBlocking {
        val repo = InMemoryAppointmentRepository()
        val createAppointment = CreateAppointmentUseCase(repo)

        val first = createAppointment(
            petId = "pet_luna",
            petName = "Luna",
            ownerName = "Yesenia",
            dateLabel = "Hoy, 15 Nov",
            timeSlot = "09:00 AM",
            reason = "Vacunación"
        )
        assertTrue(first.isSuccess)

        val duplicate = createAppointment(
            petId = "pet_kira",
            petName = "Kira",
            ownerName = "Carlos",
            dateLabel = "Hoy, 15 Nov",
            timeSlot = "09:00 AM",
            reason = "Consulta general"
        )
        assertTrue("Debe rechazar choques de horario", duplicate.isFailure)
    }

    @Test
    fun cancellingAppointmentFreesItsTimeSlot() = runBlocking {
        val repo = InMemoryAppointmentRepository()
        val getSlots = GetAvailableSlotsUseCase(repo)

        repo.updateStatus("apt_1", AppointmentStatus.CANCELLED)
        val freeSlots = getSlots("Hoy, 15 Nov")
        assertTrue("Al cancelar, 10:00 AM vuelve a quedar libre", freeSlots.contains("10:00 AM"))
    }
}
