package com.upchiapas.kahu.features.medicalrecords.data.repository

import com.upchiapas.kahu.features.medicalrecords.domain.model.MedicalRecord
import com.upchiapas.kahu.features.medicalrecords.domain.model.RecordType
import com.upchiapas.kahu.features.medicalrecords.domain.repository.MedicalRecordRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

@Singleton
class InMemoryMedicalRecordRepository @Inject constructor() : MedicalRecordRepository {

    private val records = MutableStateFlow(
        listOf(
            MedicalRecord(
                id = "rec_1",
                petId = "pet_luna",
                dateShort = "12 Nov",
                title = "Consulta general",
                summary = "Peso 25 kg · Sin novedades",
                diagnosis = "Estado físico saludable, sin signos de infección",
                treatment = "Mantener dieta balanceada e hidratación constante",
                weightKg = "25",
                nextCheckup = "12 May 2027",
                type = RecordType.CONSULTATION
            ),
            MedicalRecord(
                id = "rec_2",
                petId = "pet_luna",
                dateShort = "03 Sep",
                title = "Vacuna polivalente",
                summary = "Próxima dosis en 6 meses",
                diagnosis = "Refuerzo anual aplicado correctamente",
                treatment = "Reposo 24 h, vigilar zona de aplicación",
                weightKg = "24.8",
                nextCheckup = "03 Mar 2027",
                type = RecordType.VACCINE
            ),
            MedicalRecord(
                id = "rec_3",
                petId = "pet_luna",
                dateShort = "18 Jun",
                title = "Desparasitación",
                summary = "Dosis aplicada",
                diagnosis = "Control preventivo trimestral",
                treatment = "Tableta antiparasitaria interna",
                weightKg = "24.5",
                nextCheckup = "18 Sep 2026",
                type = RecordType.DEWORMING
            ),
            MedicalRecord(
                id = "rec_4",
                petId = "pet_kira",
                dateShort = "08 Oct",
                title = "Vacuna antirrábica",
                summary = "Aplicada sin reacciones",
                diagnosis = "Paciente sana y activa",
                treatment = "Control anual siguiente año",
                weightKg = "21",
                nextCheckup = "08 Oct 2027",
                type = RecordType.VACCINE
            ),
            MedicalRecord(
                id = "rec_5",
                petId = "pet_max",
                dateShort = "22 Oct",
                title = "Revisión dermatológica",
                summary = "Peso 29 kg · Alergia leve",
                diagnosis = "Dermatitis leve por humedad",
                treatment = "Shampoo medicado cada 5 días por 3 semanas",
                weightKg = "29",
                nextCheckup = "22 Nov 2026",
                type = RecordType.CONSULTATION
            )
        )
    )

    override fun observeRecordsByPet(petId: String): Flow<List<MedicalRecord>> =
        records.map { list -> list.filter { it.petId == petId } }

    override fun observeAllRecords(): Flow<List<MedicalRecord>> = records

    override suspend fun addRecord(record: MedicalRecord) {
        records.update { current -> listOf(record) + current }
    }
}
