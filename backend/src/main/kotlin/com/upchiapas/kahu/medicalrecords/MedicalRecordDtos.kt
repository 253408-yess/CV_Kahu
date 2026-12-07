package com.upchiapas.kahu.medicalrecords

import com.upchiapas.kahu.domain.entity.RecordType
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.OffsetDateTime

data class CreateMedicalRecordRequest(
    val appointmentId: Long? = null,
    val recordType: RecordType = RecordType.CONSULTATION,

    @field:NotBlank(message = "El motivo de la consulta es obligatorio")
    @field:Size(max = 160, message = "El motivo no debe exceder 160 caracteres")
    val reason: String = "",

    @field:NotBlank(message = "El diagnóstico es obligatorio")
    val diagnosis: String = "",

    @field:NotBlank(message = "El tratamiento o indicaciones son obligatorios")
    val treatment: String = "",

    @field:Size(max = 30, message = "El peso no debe exceder 30 caracteres")
    val weightKg: String = "",

    @field:Size(max = 80, message = "La nota de próxima revisión no debe exceder 80 caracteres")
    val nextCheckupNote: String? = null
)

data class MedicalRecordResponse(
    val id: Long,
    val petId: Long,
    val appointmentId: Long?,
    val vetName: String?,
    val recordType: RecordType,
    val reason: String,
    val diagnosis: String,
    val treatment: String,
    val weightKg: String,
    val nextCheckupNote: String?,
    val recordedAt: OffsetDateTime
)
