package com.upchiapas.kahu.pets

import com.upchiapas.kahu.common.ApiException
import com.upchiapas.kahu.common.CurrentUser
import com.upchiapas.kahu.domain.entity.PetEntity
import com.upchiapas.kahu.domain.entity.UserRole
import com.upchiapas.kahu.domain.repository.PetRepository
import com.upchiapas.kahu.domain.repository.UserRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PetService(
    private val pets: PetRepository,
    private val users: UserRepository
) {

    @Transactional(readOnly = true)
    fun list(user: CurrentUser, query: String?): List<PetResponse> {
        val cleanQuery = query?.trim().orEmpty()
        val entities = when {
            user.role == UserRole.ADMIN && cleanQuery.isNotEmpty() -> pets.searchByPetOrOwner(cleanQuery)
            user.role == UserRole.ADMIN -> pets.findAll().sortedByDescending { it.createdAt }
            else -> {
                val own = pets.findByOwnerIdOrderByCreatedAtDesc(user.id)
                if (cleanQuery.isEmpty()) own
                else own.filter {
                    it.name.contains(cleanQuery, ignoreCase = true) ||
                        it.breed.contains(cleanQuery, ignoreCase = true)
                }
            }
        }
        return entities.map { it.toResponse() }
    }

    @Transactional(readOnly = true)
    fun get(user: CurrentUser, id: Long): PetResponse = findAccessible(user, id).toResponse()

    @Transactional
    fun create(user: CurrentUser, request: CreatePetRequest): PetResponse {
        val owner = users.findById(user.id).orElse(null)
            ?: throw ApiException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado")

        val saved = pets.saveAndFlush(
            PetEntity(
                owner = owner,
                name = request.name.trim(),
                species = request.species.trim(),
                breed = request.breed.trim(),
                birthDateApprox = request.birthDateApprox.trim().ifEmpty { "Aproximada" },
                weightKg = request.weightKg.trim().ifEmpty { "Sin registrar" },
                careNotes = request.careNotes.trim().ifEmpty { "Dieta balanceada · Sin alergias" },
                photoUrl = request.photoUrl?.trim()?.ifEmpty { null }
            )
        )
        return saved.toResponse()
    }

    @Transactional
    fun update(user: CurrentUser, id: Long, request: UpdatePetRequest): PetResponse {
        val pet = findAccessible(user, id)
        pet.name = request.name.trim()
        pet.species = request.species.trim()
        pet.breed = request.breed.trim()
        pet.birthDateApprox = request.birthDateApprox.trim().ifEmpty { "Aproximada" }
        pet.weightKg = request.weightKg.trim().ifEmpty { "Sin registrar" }
        pet.careNotes = request.careNotes.trim().ifEmpty { "Dieta balanceada · Sin alergias" }
        pet.photoUrl = request.photoUrl?.trim()?.ifEmpty { null }
        return pets.saveAndFlush(pet).toResponse()
    }

    @Transactional
    fun delete(user: CurrentUser, id: Long) {
        val pet = findAccessible(user, id)
        pets.delete(pet)
    }

    private fun findAccessible(user: CurrentUser, id: Long): PetEntity {
        val pet = pets.findById(id).orElse(null)
        if (pet == null || (user.role == UserRole.CLIENT && pet.owner.id != user.id)) {
            throw ApiException(HttpStatus.NOT_FOUND, "Mascota no encontrada")
        }
        return pet
    }
}

private fun PetEntity.toResponse() = PetResponse(
    id = id!!,
    ownerId = owner.id!!,
    ownerName = owner.fullName,
    ownerPhone = owner.phone,
    name = name,
    species = species,
    breed = breed,
    birthDateApprox = birthDateApprox,
    weightKg = weightKg,
    careNotes = careNotes,
    photoUrl = photoUrl,
    createdAt = createdAt
)
