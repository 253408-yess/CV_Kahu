package com.upchiapas.kahu.pets

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.OffsetDateTime

data class CreatePetRequest(
    @field:NotBlank(message = "El nombre de la mascota es obligatorio")
    @field:Size(max = 80, message = "El nombre no debe exceder 80 caracteres")
    val name: String = "",

    @field:NotBlank(message = "La especie es obligatoria")
    @field:Size(max = 50, message = "La especie no debe exceder 50 caracteres")
    val species: String = "",

    @field:NotBlank(message = "La raza es obligatoria")
    @field:Size(max = 80, message = "La raza no debe exceder 80 caracteres")
    val breed: String = "",

    @field:Size(max = 40, message = "La fecha o edad aproximada no debe exceder 40 caracteres")
    val birthDateApprox: String = "Aproximada",

    @field:Size(max = 30, message = "El peso no debe exceder 30 caracteres")
    val weightKg: String = "Sin registrar",

    val careNotes: String = "Dieta balanceada · Sin alergias",
    val photoUrl: String? = null
)

data class UpdatePetRequest(
    @field:NotBlank(message = "El nombre de la mascota es obligatorio")
    @field:Size(max = 80, message = "El nombre no debe exceder 80 caracteres")
    val name: String = "",

    @field:NotBlank(message = "La especie es obligatoria")
    @field:Size(max = 50, message = "La especie no debe exceder 50 caracteres")
    val species: String = "",

    @field:NotBlank(message = "La raza es obligatoria")
    @field:Size(max = 80, message = "La raza no debe exceder 80 caracteres")
    val breed: String = "",

    @field:Size(max = 40, message = "La fecha o edad aproximada no debe exceder 40 caracteres")
    val birthDateApprox: String = "Aproximada",

    @field:Size(max = 30, message = "El peso no debe exceder 30 caracteres")
    val weightKg: String = "Sin registrar",

    val careNotes: String = "Dieta balanceada · Sin alergias",
    val photoUrl: String? = null
)

data class PetResponse(
    val id: Long,
    val ownerId: Long,
    val ownerName: String,
    val ownerPhone: String,
    val name: String,
    val species: String,
    val breed: String,
    val birthDateApprox: String,
    val weightKg: String,
    val careNotes: String,
    val photoUrl: String?,
    val createdAt: OffsetDateTime
)
