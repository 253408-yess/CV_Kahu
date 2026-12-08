package com.upchiapas.kahu.features.pets.domain.usecase

import com.upchiapas.kahu.features.pets.domain.repository.PetRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class DeletePetUseCase @Inject constructor(
    private val repository: PetRepository
) {
    suspend operator fun invoke(petId: String): Result<Unit> {
        if (petId.isBlank()) {
            return Result.failure(Exception("Mascota no válida"))
        }
        return try {
            repository.deletePet(petId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
