package com.upchiapas.kahu.features.auth.domain.usecase

import com.upchiapas.kahu.features.auth.domain.model.User
import com.upchiapas.kahu.features.auth.domain.repository.AuthRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String
    ): Result<User> {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        val cleanPhone = phone.trim()

        if (cleanName.length < 3) {
            return Result.failure(Exception("Escribe tu nombre completo"))
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(Exception("El correo no es válido"))
        }
        if (cleanPhone.length < 7) {
            return Result.failure(Exception("Escribe un teléfono válido"))
        }
        if (password.length < 6) {
            return Result.failure(Exception("La contraseña debe tener al menos 6 caracteres"))
        }
        if (password != confirmPassword) {
            return Result.failure(Exception("Las contraseñas no coinciden"))
        }

        return try {
            Result.success(repository.register(cleanName, cleanEmail, cleanPhone, password))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
