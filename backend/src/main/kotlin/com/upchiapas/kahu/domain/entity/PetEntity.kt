package com.upchiapas.kahu.domain.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.time.OffsetDateTime

@Entity
@Table(name = "pets")
class PetEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    var owner: UserEntity,

    @Column(name = "name", nullable = false, length = 80)
    var name: String,

    @Column(name = "species", nullable = false, length = 50)
    var species: String,

    @Column(name = "breed", nullable = false, length = 80)
    var breed: String,

    @Column(name = "birth_date_approx", nullable = false, length = 40)
    var birthDateApprox: String = "Aproximada",

    @Column(name = "weight_kg", nullable = false, length = 30)
    var weightKg: String = "Sin registrar",

    @Column(name = "care_notes", nullable = false, columnDefinition = "TEXT")
    var careNotes: String = "Dieta balanceada · Sin alergias",

    @Column(name = "photo_url", columnDefinition = "TEXT")
    var photoUrl: String? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: OffsetDateTime = OffsetDateTime.now()
) {
    @PreUpdate
    fun onUpdate() {
        updatedAt = OffsetDateTime.now()
    }
}
