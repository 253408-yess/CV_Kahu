package com.upchiapas.kahu.appointments

import com.upchiapas.kahu.common.ApiException
import com.upchiapas.kahu.common.CurrentUser
import com.upchiapas.kahu.domain.entity.AppointmentEntity
import com.upchiapas.kahu.domain.entity.AppointmentStatus
import com.upchiapas.kahu.domain.entity.UserRole
import com.upchiapas.kahu.domain.repository.AppointmentRepository
import com.upchiapas.kahu.domain.repository.PetRepository
import com.upchiapas.kahu.notifications.NotificationDispatcher
import java.time.LocalDate
import java.time.LocalTime
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AppointmentService(
    private val appointments: AppointmentRepository,
    private val pets: PetRepository,
    private val schedule: ClinicSchedule,
    private val notifications: NotificationDispatcher
) {
    private val active = listOf(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED)

    // Transiciones permitidas. CANCELLED y ATTENDED son finales.
    private val transitions = mapOf(
        AppointmentStatus.PENDING to setOf(AppointmentStatus.CONFIRMED, AppointmentStatus.CANCELLED),
        AppointmentStatus.CONFIRMED to setOf(AppointmentStatus.ATTENDED, AppointmentStatus.CANCELLED),
        AppointmentStatus.CANCELLED to emptySet(),
        AppointmentStatus.ATTENDED to emptySet()
    )

    @Transactional
    fun create(user: CurrentUser, request: CreateAppointmentRequest): AppointmentResponse {
        if (user.role != UserRole.CLIENT) {
            throw ApiException(HttpStatus.FORBIDDEN, "Solo los clientes solicitan citas")
        }
        val pet = pets.findById(request.petId!!).orElse(null)
        if (pet == null || pet.owner.id != user.id) {
            // 404 también si es de otro cliente: no revelamos que existe.
            throw ApiException(HttpStatus.NOT_FOUND, "Mascota no encontrada")
        }

        val date = request.date!!
        val slot = request.timeSlot!!
        validateSlot(date, slot)

        // Revisión rápida para dar un mensaje claro...
        if (appointments.existsActiveSlot(date, slot, active)) throw slotTaken()

        // ...y la garantía real: el índice único parcial de PostgreSQL.
        // saveAndFlush envía el INSERT ya, para atrapar aquí el choque si dos
        // solicitudes pasaron la revisión al mismo tiempo.
        val saved = try {
            appointments.saveAndFlush(
                AppointmentEntity(
                    pet = pet,
                    tutor = pet.owner,
                    appointmentDate = date,
                    timeSlot = slot,
                    reason = request.reason!!.trim()
                )
            )
        } catch (e: DataIntegrityViolationException) {
            throw slotTaken()
        }
        notifications.notifyAdmins(
            title = "Nueva solicitud de cita",
            body = "${pet.name} · $date a las $slot (${saved.reason})",
            data = mapOf("appointmentId" to saved.id.toString(), "screen" to "appointments")
        )
        return saved.toResponse()
    }

    @Transactional
    fun update(user: CurrentUser, id: Long, request: UpdateAppointmentRequest): AppointmentResponse {
        if (user.role != UserRole.CLIENT) {
            throw ApiException(HttpStatus.FORBIDDEN, "Solo el cliente edita su cita")
        }
        val appointment = find(user, id)
        if (appointment.status != AppointmentStatus.PENDING) {
            throw ApiException(HttpStatus.CONFLICT, "Solo se pueden editar citas pendientes")
        }

        val date = request.date!!
        val slot = request.timeSlot!!
        validateSlot(date, slot)

        // Si no cambia de día ni de hora, el horario sigue siendo suyo: no hay choque posible.
        val movedSlot = date != appointment.appointmentDate || slot != appointment.timeSlot
        if (movedSlot && appointments.existsActiveSlot(date, slot, active)) throw slotTaken()

        appointment.appointmentDate = date
        appointment.timeSlot = slot
        appointment.reason = request.reason!!.trim()
        return try {
            appointments.saveAndFlush(appointment).toResponse()
        } catch (e: DataIntegrityViolationException) {
            throw slotTaken()
        }
    }

    @Transactional(readOnly = true)
    fun list(user: CurrentUser, date: LocalDate?, status: AppointmentStatus?): List<AppointmentResponse> {
        val base = when {
            user.role == UserRole.CLIENT ->
                appointments.findByTutorIdOrderByAppointmentDateDescTimeSlotAsc(user.id)
                    .filter { date == null || it.appointmentDate == date }
            date != null -> appointments.findByAppointmentDateOrderByTimeSlotAsc(date)
            else -> appointments.findAll().sortedWith(compareBy({ it.appointmentDate }, { it.timeSlot }))
        }
        return base.filter { status == null || it.status == status }.map { it.toResponse() }
    }

    @Transactional(readOnly = true)
    fun get(user: CurrentUser, id: Long): AppointmentResponse = find(user, id).toResponse()

    @Transactional
    fun updateStatus(user: CurrentUser, id: Long, newStatus: AppointmentStatus): AppointmentResponse {
        val appointment = find(user, id)
        if (user.role == UserRole.CLIENT && newStatus != AppointmentStatus.CANCELLED) {
            throw ApiException(HttpStatus.FORBIDDEN, "Los clientes solo pueden cancelar sus citas")
        }
        if (newStatus !in transitions.getValue(appointment.status)) {
            throw ApiException(
                HttpStatus.CONFLICT,
                "No se puede cambiar de ${appointment.status} a $newStatus"
            )
        }
        appointment.status = newStatus
        val updated = appointments.saveAndFlush(appointment)
        if (user.role == UserRole.ADMIN &&
            (newStatus == AppointmentStatus.CONFIRMED || newStatus == AppointmentStatus.CANCELLED)
        ) {
            val statusTitle = if (newStatus == AppointmentStatus.CONFIRMED) "Cita confirmada" else "Cita cancelada"
            notifications.notifyUser(
                userId = updated.tutor.id!!,
                title = statusTitle,
                body = "${updated.pet.name} · ${updated.appointmentDate} ${updated.timeSlot}",
                data = mapOf("appointmentId" to updated.id.toString(), "screen" to "appointments")
            )
        }
        return updated.toResponse()
    }

    @Transactional(readOnly = true)
    fun availability(date: LocalDate): AvailabilityResponse {
        val occupied = appointments.findOccupiedTimeSlots(date, active).toSet()
        val closed = date.dayOfWeek in schedule.closedDays
        return AvailabilityResponse(
            date = date,
            slots = schedule.slots.map { slot ->
                SlotAvailability(slot, available = !closed && slot !in occupied && !isPast(date, slot))
            }
        )
    }

    private fun find(user: CurrentUser, id: Long): AppointmentEntity {
        val appointment = appointments.findById(id).orElse(null)
        if (appointment == null || (user.role == UserRole.CLIENT && appointment.tutor.id != user.id)) {
            throw ApiException(HttpStatus.NOT_FOUND, "Cita no encontrada")
        }
        return appointment
    }

    private fun validateSlot(date: LocalDate, slot: String) {
        if (slot !in schedule.slots) {
            throw ApiException(
                HttpStatus.BAD_REQUEST,
                "Horario no válido. Usa uno de: ${schedule.slots.joinToString()}"
            )
        }
        if (date.dayOfWeek in schedule.closedDays) {
            throw ApiException(HttpStatus.BAD_REQUEST, "La clínica no atiende ese día")
        }
        if (isPast(date, slot)) {
            throw ApiException(HttpStatus.BAD_REQUEST, "No se puede agendar en una fecha u hora pasada")
        }
    }

    private fun isPast(date: LocalDate, slot: String): Boolean {
        val today = schedule.today()
        return date.isBefore(today) || (date == today && !LocalTime.parse(slot).isAfter(schedule.now()))
    }

    private fun slotTaken() = ApiException(HttpStatus.CONFLICT, "Ese horario ya está ocupado, elige otro")
}

private fun AppointmentEntity.toResponse() = AppointmentResponse(
    id = id!!,
    petId = pet.id!!,
    petName = pet.name,
    ownerId = tutor.id!!,
    ownerName = tutor.fullName,
    date = appointmentDate,
    timeSlot = timeSlot,
    reason = reason,
    status = status,
    createdAt = createdAt
)
