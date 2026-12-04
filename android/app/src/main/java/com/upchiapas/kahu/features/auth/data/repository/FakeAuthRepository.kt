package com.upchiapas.kahu.features.auth.data.repository

import com.upchiapas.kahu.core.datastore.SessionPreferences
import com.upchiapas.kahu.features.auth.domain.model.User
import com.upchiapas.kahu.features.auth.domain.model.UserRole
import com.upchiapas.kahu.features.auth.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay

/**
 * Repositorio en memoria con persistencia de sesión local.
 * Cuando la API REST en AWS esté desplegada, se sustituye en AuthModule sin tocar la UI.
 */
@Singleton
class FakeAuthRepository @Inject constructor(
    private val sessionPreferences: SessionPreferences
) : AuthRepository {

    private data class StoredAccount(val user: User, val password: String)

    private val accounts = mutableListOf(
        StoredAccount(
            user = User(
                name = "Yesenia Guillen",
                email = "tutor@kahu.com",
                phone = "961 234 5678",
                role = UserRole.CLIENT
            ),
            password = "123456"
        ),
        StoredAccount(
            user = User(
                name = "Ana Torres",
                email = "ana.torres@correo.com",
                phone = "961 000 0000",
                role = UserRole.CLIENT
            ),
            password = "123456"
        ),
        StoredAccount(
            user = User(
                name = "Dra. Veterinaria",
                email = "admin@kahu.com",
                phone = "961 111 2233",
                role = UserRole.ADMIN
            ),
            password = "123456"
        )
    )

    override suspend fun login(email: String, password: String): User {
        delay(500)
        val match = accounts.firstOrNull {
            it.user.email.equals(email.trim(), ignoreCase = true) && it.password == password
        } ?: throw Exception("Correo o contraseña incorrectos")

        sessionPreferences.saveUser(match.user)
        return match.user
    }

    override suspend fun register(
        name: String,
        email: String,
        phone: String,
        password: String
    ): User {
        delay(500)
        val exists = accounts.any { it.user.email.equals(email.trim(), ignoreCase = true) }
        if (exists) {
            throw Exception("Ya existe una cuenta con ese correo")
        }
        // El registro solo crea cuentas de tutor (CLIENT)
        val newUser = User(
            name = name.trim(),
            email = email.trim(),
            phone = phone.trim(),
            role = UserRole.CLIENT
        )
        accounts.add(StoredAccount(newUser, password))
        sessionPreferences.saveUser(newUser)
        return newUser
    }

    override fun getCurrentSession(): User? = sessionPreferences.getSavedUser()

    override fun logout() {
        sessionPreferences.clearSession()
    }
}
