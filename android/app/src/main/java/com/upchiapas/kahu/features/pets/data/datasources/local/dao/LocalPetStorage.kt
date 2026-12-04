package com.upchiapas.kahu.features.pets.data.datasources.local.dao

import android.content.Context
import com.upchiapas.kahu.features.pets.domain.model.Pet
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Almacenamiento local de mascotas para consulta sin conexión.
 * Guarda y recupera las mascotas en el almacenamiento interno del dispositivo.
 */
@Singleton
class LocalPetStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val cacheFile: File
        get() = File(context.filesDir, "kahu_pets_cache.json")

    suspend fun loadPets(): List<Pet> = withContext(Dispatchers.IO) {
        if (!cacheFile.exists()) return@withContext emptyList()
        runCatching {
            val array = JSONArray(cacheFile.readText())
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        Pet(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            species = obj.getString("species"),
                            breed = obj.getString("breed"),
                            birthDateApprox = obj.optString("birthDateApprox", ""),
                            ageLabel = obj.optString("ageLabel", ""),
                            weightKg = obj.optString("weightKg", ""),
                            ownerName = obj.optString("ownerName", ""),
                            ownerPhone = obj.optString("ownerPhone", ""),
                            careNotes = obj.optString("careNotes", "Dieta balanceada · Sin alergias"),
                            photoPath = obj.optString("photoPath", "").ifEmpty { null }
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    suspend fun savePets(pets: List<Pet>) = withContext(Dispatchers.IO) {
        runCatching {
            val array = JSONArray()
            pets.forEach { pet ->
                array.put(
                    JSONObject().apply {
                        put("id", pet.id)
                        put("name", pet.name)
                        put("species", pet.species)
                        put("breed", pet.breed)
                        put("birthDateApprox", pet.birthDateApprox)
                        put("ageLabel", pet.ageLabel)
                        put("weightKg", pet.weightKg)
                        put("ownerName", pet.ownerName)
                        put("ownerPhone", pet.ownerPhone)
                        put("careNotes", pet.careNotes)
                        put("photoPath", pet.photoPath ?: "")
                    }
                )
            }
            cacheFile.writeText(array.toString())
        }
    }
}
