package com.upchiapas.kahu.features.medicalrecords.domain.repository

import com.upchiapas.kahu.features.medicalrecords.domain.model.MedicalRecord
import kotlinx.coroutines.flow.Flow

interface MedicalRecordRepository {
    fun observeRecordsByPet(petId: String): Flow<List<MedicalRecord>>
    fun observeAllRecords(): Flow<List<MedicalRecord>>
    suspend fun addRecord(record: MedicalRecord)
}
