package com.upchiapas.kahu.features.pets.data.datasources.local.dao

import com.upchiapas.kahu.features.pets.data.datasources.local.entities.toDomain
import com.upchiapas.kahu.features.pets.data.datasources.local.entities.toEntity
import com.upchiapas.kahu.features.pets.domain.model.Pet
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Almacenamiento local de mascotas respaldado por Room + SQLite para consulta sin conexión.
 */
@Singleton
class LocalPetStorage @Inject constructor(
    private val petDao: PetDao
) {
    suspend fun loadPets(): List<Pet> =
        runCatching { petDao.getAll().map { it.toDomain() } }.getOrDefault(emptyList())

    suspend fun savePets(pets: List<Pet>) {
        runCatching { petDao.replaceAll(pets.map { it.toEntity() }) }
    }
}
