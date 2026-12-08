package com.upchiapas.kahu.features.pets.data.repository

import com.upchiapas.kahu.core.network.ApiCallExecutor
import com.upchiapas.kahu.features.pets.data.datasources.local.dao.LocalPetStorage
import com.upchiapas.kahu.features.pets.data.datasources.remote.api.PetApi
import com.upchiapas.kahu.features.pets.data.datasources.remote.models.CreatePetRequestDto
import com.upchiapas.kahu.features.pets.data.datasources.remote.models.PetResponseDto
import com.upchiapas.kahu.features.pets.data.datasources.remote.models.UpdatePetRequestDto
import com.upchiapas.kahu.features.pets.domain.model.Pet
import com.upchiapas.kahu.features.pets.domain.repository.PetRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Singleton
class ApiPetRepository @Inject constructor(
    private val api: PetApi,
    private val callExecutor: ApiCallExecutor,
    private val localStorage: LocalPetStorage
) : PetRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val petsFlow = MutableStateFlow<List<Pet>>(emptyList())

    override fun observePets(): Flow<List<Pet>> = petsFlow.onStart {
        scope.launch { refreshFromCache() }
    }

    override suspend fun addPet(pet: Pet) {
        val created = callExecutor.execute {
            api.create(
                CreatePetRequestDto(
                    name = pet.name,
                    species = pet.species,
                    breed = pet.breed,
                    birthDateApprox = pet.birthDateApprox,
                    weightKg = pet.weightKg,
                    careNotes = pet.careNotes,
                    photoUrl = pet.photoPath
                )
            )
        }.toDomain()
        petsFlow.update { current -> listOf(created) + current.filterNot { it.id == created.id } }
        localStorage.savePets(petsFlow.value)
    }

    override suspend fun updatePet(pet: Pet): Pet {
        val numericId = pet.id.toLongOrNull()
            ?: throw IllegalArgumentException("Identificador de mascota inválido")
        val updated = callExecutor.execute {
            api.update(
                id = numericId,
                body = UpdatePetRequestDto(
                    name = pet.name,
                    species = pet.species,
                    breed = pet.breed,
                    birthDateApprox = pet.birthDateApprox,
                    weightKg = pet.weightKg,
                    careNotes = pet.careNotes,
                    photoUrl = pet.photoPath
                )
            )
        }.toDomain()
        petsFlow.update { list -> list.map { if (it.id == updated.id) updated else it } }
        localStorage.savePets(petsFlow.value)
        return updated
    }

    override suspend fun deletePet(petId: String) {
        val numericId = petId.toLongOrNull()
            ?: throw IllegalArgumentException("Identificador de mascota inválido")
        callExecutor.execute {
            val response = api.delete(numericId)
            if (!response.isSuccessful) {
                throw retrofit2.HttpException(response)
            }
        }
        petsFlow.update { list -> list.filterNot { it.id == petId } }
        localStorage.savePets(petsFlow.value)
    }

    override suspend fun updatePetWeight(petId: String, newWeightKg: String) {
        if (newWeightKg.isBlank()) return
        val formatted = if (newWeightKg.endsWith("kg", ignoreCase = true)) newWeightKg else "$newWeightKg kg"
        petsFlow.update { list -> list.map { if (it.id == petId) it.copy(weightKg = formatted) else it } }
        localStorage.savePets(petsFlow.value)
    }

    override suspend fun refreshFromCache(): List<Pet> {
        return try {
            val remote = callExecutor.execute { api.list() }.map { it.toDomain() }
            petsFlow.value = remote
            localStorage.savePets(remote)
            remote
        } catch (_: Exception) {
            val cached = localStorage.loadPets()
            if (cached.isNotEmpty()) petsFlow.value = cached
            petsFlow.value
        }
    }

    private fun PetResponseDto.toDomain() = Pet(
        id = id.toString(),
        name = name,
        species = species,
        breed = breed,
        birthDateApprox = birthDateApprox,
        ageLabel = birthDateApprox,
        weightKg = weightKg,
        ownerName = ownerName,
        ownerPhone = ownerPhone,
        careNotes = careNotes,
        photoPath = photoUrl
    )
}
