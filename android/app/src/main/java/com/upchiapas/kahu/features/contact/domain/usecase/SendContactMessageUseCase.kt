package com.upchiapas.kahu.features.contact.domain.usecase

import com.upchiapas.kahu.features.contact.domain.model.ContactMessage
import com.upchiapas.kahu.features.contact.domain.repository.ContactRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class SendContactMessageUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    suspend operator fun invoke(
        senderName: String,
        senderEmail: String,
        subject: String,
        body: String
    ): Result<Unit> {
        if (senderName.trim().length < 2) {
            return Result.failure(Exception("Escribe tu nombre"))
        }
        if (!senderEmail.contains("@")) {
            return Result.failure(Exception("Escribe un correo válido"))
        }
        if (subject.trim().length < 3) {
            return Result.failure(Exception("Escribe el asunto"))
        }
        if (body.trim().length < 10) {
            return Result.failure(Exception("El mensaje debe tener mínimo 10 caracteres"))
        }

        // Si la API falla (sin red, 400, 401...), el mensaje de error llega a la pantalla.
        return try {
            repository.sendMessage(
                ContactMessage(
                    senderName = senderName.trim(),
                    senderEmail = senderEmail.trim(),
                    subject = subject.trim(),
                    body = body.trim()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
