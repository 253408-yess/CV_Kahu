package com.upchiapas.kahu.features.pets.domain.usecase

import com.upchiapas.kahu.features.pets.domain.model.Pet
import com.upchiapas.kahu.features.pets.domain.repository.PetRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class UpdatePetUseCase @Inject constructor(
    private val repository: PetRepository
) {
    suspend operator fun invoke(
        current: Pet,
        name: String,
        species: String,
        breed: String,
        birthDateApprox: String,
        weightKg: String,
        careNotes: String,
        photoPath: String?
    ): Result<Pet> {
        val cleanName = name.trim()
        val cleanSpecies = species.trim()
        val cleanBreed = breed.trim()
        val cleanBirth = birthDateApprox.trim()
        val cleanWeight = weightKg.trim()
        val cleanNotes = careNotes.trim()

        if (cleanName.isEmpty()) {
            return Result.failure(Exception("Escribe el nombre de tu mascota"))
        }
        if (cleanSpecies.isEmpty()) {
            return Result.failure(Exception("Escribe la especie (ej. Perro, Gato)"))
        }
        if (cleanBreed.isEmpty()) {
            return Result.failure(Exception("Escribe la raza o Mestizo"))
        }

        val updated = current.copy(
            name = cleanName,
            species = cleanSpecies,
            breed = cleanBreed,
            birthDateApprox = cleanBirth.ifEmpty { "Aproximada" },
            ageLabel = cleanBirth.ifEmpty { current.ageLabel },
            weightKg = cleanWeight.ifEmpty { "Sin registrar" },
            careNotes = cleanNotes.ifEmpty { "Dieta balanceada · Sin alergias" },
            photoPath = photoPath
        )

        return try {
            Result.success(repository.updatePet(updated))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
