package com.upchiapas.kahu.medicalrecords

import com.upchiapas.kahu.common.ApiException
import com.upchiapas.kahu.common.CurrentUser
import com.upchiapas.kahu.domain.entity.AppointmentStatus
import com.upchiapas.kahu.domain.entity.MedicalRecordEntity
import com.upchiapas.kahu.domain.entity.RecordType
import com.upchiapas.kahu.domain.entity.UserRole
import com.upchiapas.kahu.domain.repository.AppointmentRepository
import com.upchiapas.kahu.domain.repository.MedicalRecordRepository
import com.upchiapas.kahu.domain.repository.PetRepository
import com.upchiapas.kahu.domain.repository.UserRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class MedicalRecordService(
    private val records: MedicalRecordRepository,
    private val pets: PetRepository,
    private val appointments: AppointmentRepository,
    private val users: UserRepository
) {

    @Transactional(readOnly = true)
    fun listByPet(user: CurrentUser, petId: Long, type: RecordType?): List<MedicalRecordResponse> {
        val pet = pets.findById(petId).orElse(null)
        if (pet == null || (user.role == UserRole.CLIENT && pet.owner.id != user.id)) {
            throw ApiException(HttpStatus.NOT_FOUND, "Mascota no encontrada")
        }
        val list = if (type != null) {
            records.findByPetIdAndRecordTypeOrderByRecordedAtDesc(petId, type)
        } else {
            records.findByPetIdOrderByRecordedAtDesc(petId)
        }
        return list.map { it.toResponse() }
    }

    @Transactional
    fun create(user: CurrentUser, petId: Long, request: CreateMedicalRecordRequest): MedicalRecordResponse {
        if (user.role != UserRole.ADMIN) {
            throw ApiException(HttpStatus.FORBIDDEN, "Solo el médico veterinario puede registrar consultas")
        }

        val pet = pets.findById(petId).orElse(null)
            ?: throw ApiException(HttpStatus.NOT_FOUND, "Mascota no encontrada")
        val vet = users.findById(user.id).orElse(null)

        val appointment = request.appointmentId?.let { aptId ->
            appointments.findById(aptId).orElseThrow {
                ApiException(HttpStatus.NOT_FOUND, "Cita no encontrada")
            }
        }

        val cleanWeight = request.weightKg.trim()
        if (cleanWeight.isNotEmpty()) {
            pet.weightKg = if (cleanWeight.endsWith("kg", ignoreCase = true)) cleanWeight else "$cleanWeight kg"
            pets.save(pet)
        }

        if (appointment != null &&
            (appointment.status == AppointmentStatus.PENDING || appointment.status == AppointmentStatus.CONFIRMED)
        ) {
            appointment.status = AppointmentStatus.ATTENDED
            appointments.save(appointment)
        }

        val saved = records.saveAndFlush(
            MedicalRecordEntity(
                pet = pet,
                appointment = appointment,
                vet = vet,
                recordType = request.recordType,
                reason = request.reason.trim(),
                diagnosis = request.diagnosis.trim(),
                treatment = request.treatment.trim(),
                weightKg = cleanWeight.ifEmpty { "--" },
                nextCheckupNote = request.nextCheckupNote?.trim()?.ifEmpty { null }
            )
        )
        return saved.toResponse()
    }
}

private fun MedicalRecordEntity.toResponse() = MedicalRecordResponse(
    id = id!!,
    petId = pet.id!!,
    appointmentId = appointment?.id,
    vetName = vet?.fullName,
    recordType = recordType,
    reason = reason,
    diagnosis = diagnosis,
    treatment = treatment,
    weightKg = weightKg,
    nextCheckupNote = nextCheckupNote,
    recordedAt = recordedAt
)
