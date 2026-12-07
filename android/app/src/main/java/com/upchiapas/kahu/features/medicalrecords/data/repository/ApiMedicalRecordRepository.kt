package com.upchiapas.kahu.features.medicalrecords.data.repository

import com.upchiapas.kahu.core.network.ApiCallExecutor
import com.upchiapas.kahu.features.medicalrecords.data.datasources.remote.api.MedicalRecordApi
import com.upchiapas.kahu.features.medicalrecords.data.datasources.remote.models.CreateMedicalRecordRequestDto
import com.upchiapas.kahu.features.medicalrecords.data.datasources.remote.models.MedicalRecordResponseDto
import com.upchiapas.kahu.features.medicalrecords.domain.model.MedicalRecord
import com.upchiapas.kahu.features.medicalrecords.domain.model.RecordType
import com.upchiapas.kahu.features.medicalrecords.domain.repository.MedicalRecordRepository
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Singleton
class ApiMedicalRecordRepository @Inject constructor(
    private val api: MedicalRecordApi,
    private val callExecutor: ApiCallExecutor
) : MedicalRecordRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val recordsByPet = MutableStateFlow<Map<String, List<MedicalRecord>>>(emptyMap())

    override fun observeRecordsByPet(petId: String): Flow<List<MedicalRecord>> =
        recordsByPet
            .map { it[petId].orEmpty() }
            .onStart {
                val numericId = petId.toLongOrNull() ?: return@onStart
                scope.launch { refreshForPet(petId, numericId) }
            }

    override fun observeAllRecords(): Flow<List<MedicalRecord>> =
        recordsByPet.map { map -> map.values.flatten() }

    override suspend fun addRecord(record: MedicalRecord) {
        val numericPetId = record.petId.toLongOrNull()
            ?: throw IllegalArgumentException("Identificador de mascota inválido")

        val created = callExecutor.execute {
            api.create(
                petId = numericPetId,
                body = CreateMedicalRecordRequestDto(
                    recordType = record.type.name,
                    reason = record.title,
                    diagnosis = record.diagnosis,
                    treatment = record.treatment,
                    weightKg = record.weightKg.takeUnless { it == "--" }.orEmpty(),
                    nextCheckupNote = record.nextCheckup.ifBlank { null }
                )
            )
        }.toDomain()

        recordsByPet.update { current ->
            val updatedList = listOf(created) + current[record.petId].orEmpty().filterNot { it.id == created.id }
            current + (record.petId to updatedList)
        }
    }

    private suspend fun refreshForPet(petIdKey: String, numericPetId: Long) {
        runCatching {
            val remote = callExecutor.execute { api.listByPet(numericPetId) }.map { it.toDomain() }
            recordsByPet.update { current -> current + (petIdKey to remote) }
        }
    }

    private fun MedicalRecordResponseDto.toDomain(): MedicalRecord {
        val parsedType = runCatching { RecordType.valueOf(recordType.uppercase()) }
            .getOrDefault(RecordType.CONSULTATION)
        val cleanWeight = weightKg.trim().ifEmpty { "--" }
        val summaryText = buildString {
            if (cleanWeight != "--") append("Peso $cleanWeight · ")
            append(diagnosis)
        }
        return MedicalRecord(
            id = id.toString(),
            petId = petId.toString(),
            dateShort = formatIsoDateShort(recordedAt),
            title = reason,
            summary = summaryText,
            diagnosis = diagnosis,
            treatment = treatment,
            weightKg = cleanWeight,
            nextCheckup = nextCheckupNote?.takeIf { it.isNotBlank() } ?: "Sin próxima revisión",
            type = parsedType
        )
    }

    private fun formatIsoDateShort(isoDateTime: String): String {
        val datePart = isoDateTime.take(10)
        if (datePart.length < 10) return "Hoy"
        return runCatching {
            val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(datePart)
            if (parsed != null) {
                SimpleDateFormat("dd MMM", Locale("es", "MX")).format(parsed)
            } else {
                datePart
            }
        }.getOrDefault(datePart)
    }
}
