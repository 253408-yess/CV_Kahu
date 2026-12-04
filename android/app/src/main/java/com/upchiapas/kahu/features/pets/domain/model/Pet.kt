package com.upchiapas.kahu.features.pets.domain.model

data class Pet(
    val id: String,
    val name: String,
    val species: String,
    val breed: String,
    val birthDateApprox: String,
    val ageLabel: String,
    val weightKg: String,
    val ownerName: String,
    val ownerPhone: String,
    val careNotes: String = "Dieta balanceada · Sin alergias",
    val photoPath: String? = null
)
