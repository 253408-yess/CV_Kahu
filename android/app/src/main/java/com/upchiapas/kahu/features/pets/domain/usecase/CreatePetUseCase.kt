package com.upchiapas.kahu.features.pets.domain.usecase

import com.upchiapas.kahu.features.pets.domain.model.Pet
import com.upchiapas.kahu.features.pets.domain.repository.PetRepository
import javax.inject.Inject

class CreatePetUseCase @Inject constructor(
    private val repository: PetRepository
) {
    suspend operator fun invoke(
        name: String,
        species: String,
        breed: String,
        birthDateApprox: String,
        ownerName: String,
        ownerPhone: String,
        photoPath: String?
    ): Result<Pet> {
        val cleanName = name.trim()
        val cleanSpecies = species.trim()
        val cleanBreed = breed.trim()
        val cleanBirth = birthDateApprox.trim()

        if (cleanName.isEmpty()) {
            return Result.failure(Exception("Escribe el nombre de tu mascota"))
        }
        if (cleanSpecies.isEmpty()) {
            return Result.failure(Exception("Escribe la especie (ej. Perro, Gato)"))
        }
        if (cleanBreed.isEmpty()) {
            return Result.failure(Exception("Escribe la raza o Mestizo"))
        }

        val pet = Pet(
            id = "pet_${System.currentTimeMillis()}",
            name = cleanName,
            species = cleanSpecies,
            breed = cleanBreed,
            birthDateApprox = cleanBirth.ifEmpty { "Aproximada" },
            ageLabel = cleanBirth.ifEmpty { "1 año" },
            weightKg = "Sin registrar",
            ownerName = ownerName.ifEmpty { "Tutor Kahú" },
            ownerPhone = ownerPhone.ifEmpty { "961 000 0000" },
            photoPath = photoPath
        )
        repository.addPet(pet)
        return Result.success(pet)
    }
}
