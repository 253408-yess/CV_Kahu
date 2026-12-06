package com.upchiapas.kahu.domain.repository

import com.upchiapas.kahu.domain.entity.MedicalRecordEntity
import com.upchiapas.kahu.domain.entity.RecordType
import org.springframework.data.jpa.repository.JpaRepository

interface MedicalRecordRepository : JpaRepository<MedicalRecordEntity, Long> {

    fun findByPetIdOrderByRecordedAtDesc(petId: Long): List<MedicalRecordEntity>

    fun findByPetIdAndRecordTypeOrderByRecordedAtDesc(
        petId: Long,
        recordType: RecordType
    ): List<MedicalRecordEntity>
}
