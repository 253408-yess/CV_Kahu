package com.upchiapas.kahu.domain.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.OffsetDateTime

enum class RecordType {
    CONSULTATION,
    VACCINE,
    DEWORMING
}

@Entity
@Table(name = "medical_records")
class MedicalRecordEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pet_id", nullable = false)
    var pet: PetEntity,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id")
    var appointment: AppointmentEntity? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vet_id")
    var vet: UserEntity? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "record_type", nullable = false, length = 20)
    var recordType: RecordType = RecordType.CONSULTATION,

    @Column(name = "reason", nullable = false, length = 160)
    var reason: String,

    @Column(name = "diagnosis", nullable = false, columnDefinition = "TEXT")
    var diagnosis: String,

    @Column(name = "treatment", nullable = false, columnDefinition = "TEXT")
    var treatment: String,

    @Column(name = "weight_kg", nullable = false, length = 30)
    var weightKg: String = "--",

    @Column(name = "next_checkup_note", length = 80)
    var nextCheckupNote: String? = null,

    @Column(name = "recorded_at", nullable = false, updatable = false)
    val recordedAt: OffsetDateTime = OffsetDateTime.now()
)
