package com.upchiapas.kahu.features.pets.data.repository

import com.upchiapas.kahu.features.pets.data.datasources.local.dao.LocalPetStorage
import com.upchiapas.kahu.features.pets.domain.model.Pet
import com.upchiapas.kahu.features.pets.domain.repository.PetRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Singleton
class CachedPetRepository @Inject constructor(
    private val localStorage: LocalPetStorage
) : PetRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val petsFlow = MutableStateFlow(defaultPets())

    init {
        scope.launch {
            val cached = localStorage.loadPets()
            if (cached.isNotEmpty()) {
                petsFlow.value = cached
            } else {
                localStorage.savePets(petsFlow.value)
            }
        }
    }

    override fun observePets(): Flow<List<Pet>> = petsFlow

    override suspend fun addPet(pet: Pet) {
        petsFlow.update { current -> listOf(pet) + current }
        localStorage.savePets(petsFlow.value)
    }

    override suspend fun updatePet(pet: Pet): Pet {
        petsFlow.update { current -> current.map { if (it.id == pet.id) pet else it } }
        localStorage.savePets(petsFlow.value)
        return pet
    }

    override suspend fun deletePet(petId: String) {
        petsFlow.update { current -> current.filterNot { it.id == petId } }
        localStorage.savePets(petsFlow.value)
    }

    override suspend fun updatePetWeight(petId: String, newWeightKg: String) {
        if (newWeightKg.isBlank()) return
        val formatted = if (newWeightKg.endsWith("kg", ignoreCase = true)) {
            newWeightKg
        } else {
            "$newWeightKg kg"
        }
        petsFlow.update { current ->
            current.map { if (it.id == petId) it.copy(weightKg = formatted) else it }
        }
        localStorage.savePets(petsFlow.value)
    }

    override suspend fun refreshFromCache(): List<Pet> {
        val cached = localStorage.loadPets()
        if (cached.isNotEmpty()) {
            petsFlow.value = cached
        }
        return petsFlow.value
    }

    private fun defaultPets(): List<Pet> = listOf(
        Pet(
            id = "pet_luna",
            name = "Luna",
            species = "Perra",
            breed = "Golden Retriever",
            birthDateApprox = "2023",
            ageLabel = "3 años",
            weightKg = "25 kg",
            ownerName = "Ana Torres",
            ownerPhone = "961 000 0000",
            careNotes = "Dieta balanceada · Sin alergias"
        ),
        Pet(
            id = "pet_kira",
            name = "Kira",
            species = "Perra",
            breed = "Husky Siberiano",
            birthDateApprox = "2024",
            ageLabel = "2 años",
            weightKg = "21 kg",
            ownerName = "Carlos Ruiz",
            ownerPhone = "961 234 5678",
            careNotes = "Cepillado semanal · Activa"
        ),
        Pet(
            id = "pet_max",
            name = "Max",
            species = "Perro",
            breed = "Labrador",
            birthDateApprox = "2022",
            ageLabel = "4 años",
            weightKg = "29 kg",
            ownerName = "Marta López",
            ownerPhone = "961 345 6789",
            careNotes = "Shampoo medicado · Control dermatológico"
        ),
        Pet(
            id = "pet_michi",
            name = "Michi",
            species = "Gato",
            breed = "Gato siamés",
            birthDateApprox = "2025",
            ageLabel = "1 año",
            weightKg = "4.2 kg",
            ownerName = "Laura Díaz",
            ownerPhone = "961 456 7890",
            careNotes = "Interior · Alimento urinary"
        )
    )
}
