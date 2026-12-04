package com.upchiapas.kahu.features.pets.domain.usecase

import com.upchiapas.kahu.features.pets.domain.model.Pet
import com.upchiapas.kahu.features.pets.domain.repository.PetRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetPetsUseCase @Inject constructor(
    private val repository: PetRepository
) {
    operator fun invoke(): Flow<List<Pet>> = repository.observePets()
}
