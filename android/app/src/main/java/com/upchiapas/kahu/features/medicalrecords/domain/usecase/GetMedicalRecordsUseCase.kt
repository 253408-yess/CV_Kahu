package com.upchiapas.kahu.features.medicalrecords.domain.usecase

import com.upchiapas.kahu.features.medicalrecords.domain.model.MedicalRecord
import com.upchiapas.kahu.features.medicalrecords.domain.repository.MedicalRecordRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetMedicalRecordsUseCase @Inject constructor(
    private val repository: MedicalRecordRepository
) {
    operator fun invoke(petId: String): Flow<List<MedicalRecord>> =
        repository.observeRecordsByPet(petId)
}
