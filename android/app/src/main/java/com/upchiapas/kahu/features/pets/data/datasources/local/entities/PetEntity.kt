package com.upchiapas.kahu.features.pets.data.datasources.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.upchiapas.kahu.features.pets.domain.model.Pet

@Entity(tableName = "pets")
data class PetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val species: String,
    val breed: String,
    val birthDateApprox: String,
    val ageLabel: String,
    val weightKg: String,
    val ownerName: String,
    val ownerPhone: String,
    val careNotes: String,
    val photoPath: String?
)

fun PetEntity.toDomain() = Pet(
    id = id,
    name = name,
    species = species,
    breed = breed,
    birthDateApprox = birthDateApprox,
    ageLabel = ageLabel,
    weightKg = weightKg,
    ownerName = ownerName,
    ownerPhone = ownerPhone,
    careNotes = careNotes,
    photoPath = photoPath
)

fun Pet.toEntity() = PetEntity(
    id = id,
    name = name,
    species = species,
    breed = breed,
    birthDateApprox = birthDateApprox,
    ageLabel = ageLabel,
    weightKg = weightKg,
    ownerName = ownerName,
    ownerPhone = ownerPhone,
    careNotes = careNotes,
    photoPath = photoPath
)
