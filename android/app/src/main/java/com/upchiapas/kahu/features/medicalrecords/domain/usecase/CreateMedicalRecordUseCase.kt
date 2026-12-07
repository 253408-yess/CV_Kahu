package com.upchiapas.kahu.features.medicalrecords.domain.usecase

import com.upchiapas.kahu.features.medicalrecords.domain.model.MedicalRecord
import com.upchiapas.kahu.features.medicalrecords.domain.model.RecordType
import com.upchiapas.kahu.features.medicalrecords.domain.repository.MedicalRecordRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

import kotlin.coroutines.cancellation.CancellationException

class CreateMedicalRecordUseCase @Inject constructor(
    private val repository: MedicalRecordRepository
) {
    suspend operator fun invoke(
        petId: String,
        reason: String,
        diagnosis: String,
        treatment: String,
        weightKg: String,
        nextCheckup: String
    ): Result<MedicalRecord> {
        val cleanReason = reason.trim()
        val cleanDiagnosis = diagnosis.trim()
        val cleanTreatment = treatment.trim()
        val cleanWeight = weightKg.trim()

        if (cleanReason.isEmpty()) {
            return Result.failure(Exception("Escribe el motivo de la consulta"))
        }
        if (cleanDiagnosis.isEmpty()) {
            return Result.failure(Exception("Escribe el diagnóstico"))
        }
        if (cleanTreatment.isEmpty()) {
            return Result.failure(Exception("Escribe el tratamiento o indicaciones"))
        }

        val dateLabel = SimpleDateFormat("dd MMM", Locale("es", "MX")).format(Date())
        val summaryText = buildString {
            if (cleanWeight.isNotEmpty()) append("Peso $cleanWeight kg · ")
            append(cleanDiagnosis)
        }
        val type = when {
            cleanReason.contains("vacun", ignoreCase = true) -> RecordType.VACCINE
            cleanReason.contains("desparasit", ignoreCase = true) -> RecordType.DEWORMING
            else -> RecordType.CONSULTATION
        }

        val record = MedicalRecord(
            id = "rec_${System.currentTimeMillis()}",
            petId = petId,
            dateShort = dateLabel,
            title = cleanReason,
            summary = summaryText,
            diagnosis = cleanDiagnosis,
            treatment = cleanTreatment,
            weightKg = cleanWeight.ifEmpty { "--" },
            nextCheckup = nextCheckup.trim().ifEmpty { "En 6 meses" },
            type = type
        )
        return try {
            repository.addRecord(record)
            Result.success(record)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
