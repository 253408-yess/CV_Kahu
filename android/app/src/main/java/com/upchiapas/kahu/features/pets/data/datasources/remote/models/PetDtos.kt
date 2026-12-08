package com.upchiapas.kahu.features.pets.data.datasources.remote.models

import kotlinx.serialization.Serializable

@Serializable
data class CreatePetRequestDto(
    val name: String,
    val species: String,
    val breed: String,
    val birthDateApprox: String = "Aproximada",
    val weightKg: String = "Sin registrar",
    val careNotes: String = "Dieta balanceada · Sin alergias",
    val photoUrl: String? = null
)

@Serializable
data class UpdatePetRequestDto(
    val name: String,
    val species: String,
    val breed: String,
    val birthDateApprox: String = "Aproximada",
    val weightKg: String = "Sin registrar",
    val careNotes: String = "Dieta balanceada · Sin alergias",
    val photoUrl: String? = null
)

@Serializable
data class PetResponseDto(
    val id: Long,
    val ownerId: Long,
    val ownerName: String,
    val ownerPhone: String,
    val name: String,
    val species: String,
    val breed: String,
    val birthDateApprox: String,
    val weightKg: String,
    val careNotes: String,
    val photoUrl: String? = null,
    val createdAt: String = ""
)
