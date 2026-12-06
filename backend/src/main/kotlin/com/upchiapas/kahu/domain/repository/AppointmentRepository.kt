package com.upchiapas.kahu.domain.repository

import com.upchiapas.kahu.domain.entity.AppointmentEntity
import com.upchiapas.kahu.domain.entity.AppointmentStatus
import java.time.LocalDate
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface AppointmentRepository : JpaRepository<AppointmentEntity, Long> {

    fun findByAppointmentDateOrderByTimeSlotAsc(appointmentDate: LocalDate): List<AppointmentEntity>

    fun findByTutorIdOrderByAppointmentDateDescTimeSlotAsc(tutorId: Long): List<AppointmentEntity>

    fun findByPetIdOrderByAppointmentDateDescTimeSlotAsc(petId: Long): List<AppointmentEntity>

    @Query(
        """
        SELECT a.timeSlot FROM AppointmentEntity a
        WHERE a.appointmentDate = :date
          AND a.status IN :activeStatuses
        """
    )
    fun findOccupiedTimeSlots(
        @Param("date") date: LocalDate,
        @Param("activeStatuses") activeStatuses: Collection<AppointmentStatus> = listOf(
            AppointmentStatus.PENDING,
            AppointmentStatus.CONFIRMED
        )
    ): List<String>

    @Query(
        """
        SELECT COUNT(a) > 0 FROM AppointmentEntity a
        WHERE a.appointmentDate = :date
          AND a.timeSlot = :timeSlot
          AND a.status IN :activeStatuses
        """
    )
    fun existsActiveSlot(
        @Param("date") date: LocalDate,
        @Param("timeSlot") timeSlot: String,
        @Param("activeStatuses") activeStatuses: Collection<AppointmentStatus> = listOf(
            AppointmentStatus.PENDING,
            AppointmentStatus.CONFIRMED
        )
    ): Boolean
}
