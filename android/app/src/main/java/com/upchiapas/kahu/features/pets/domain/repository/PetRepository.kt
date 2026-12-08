package com.upchiapas.kahu.features.pets.domain.repository

import com.upchiapas.kahu.features.pets.domain.model.Pet
import kotlinx.coroutines.flow.Flow

interface PetRepository {
    fun observePets(): Flow<List<Pet>>
    suspend fun addPet(pet: Pet)
    suspend fun updatePet(pet: Pet): Pet
    suspend fun deletePet(petId: String)
    suspend fun updatePetWeight(petId: String, newWeightKg: String)
    suspend fun refreshFromCache(): List<Pet>
}
