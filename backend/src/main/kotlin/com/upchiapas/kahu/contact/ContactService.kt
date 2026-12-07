package com.upchiapas.kahu.contact

import com.upchiapas.kahu.common.ApiException
import com.upchiapas.kahu.common.CurrentUser
import com.upchiapas.kahu.domain.entity.ContactMessageEntity
import com.upchiapas.kahu.domain.entity.UserRole
import com.upchiapas.kahu.domain.repository.ClinicInfoRepository
import com.upchiapas.kahu.domain.repository.ContactMessageRepository
import com.upchiapas.kahu.domain.repository.UserRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ContactService(
    private val clinic: ClinicInfoRepository,
    private val messages: ContactMessageRepository,
    private val users: UserRepository
) {

    @Transactional(readOnly = true)
    fun clinicInfo(): ClinicInfoResponse {
        val info = clinic.findAll().firstOrNull()
            ?: throw ApiException(HttpStatus.NOT_FOUND, "La información de la clínica no está disponible")
        return ClinicInfoResponse(
            name = info.name,
            address = info.address,
            schedule = info.schedule,
            phone = info.phone,
            email = info.email,
            latitude = info.latitude,
            longitude = info.longitude
        )
    }

    @Transactional
    fun send(user: CurrentUser, request: ContactRequest): ContactSentResponse {
        val saved = messages.save(
            ContactMessageEntity(
                user = users.findById(user.id).orElseThrow(),
                senderName = request.name!!.trim(),
                senderEmail = request.email!!.trim(),
                subject = request.subject!!.trim(),
                body = request.message!!.trim()
            )
        )
        return ContactSentResponse(id = saved.id!!, createdAt = saved.createdAt)
    }

    @Transactional(readOnly = true)
    fun list(user: CurrentUser, unreadOnly: Boolean): List<ContactMessageResponse> {
        requireAdmin(user)
        val found = if (unreadOnly) {
            messages.findByIsReadFalseOrderByCreatedAtDesc()
        } else {
            messages.findAll().sortedByDescending { it.createdAt }
        }
        return found.map { it.toResponse() }
    }

    @Transactional
    fun markRead(user: CurrentUser, id: Long): ContactMessageResponse {
        requireAdmin(user)
        val message = messages.findById(id).orElse(null)
            ?: throw ApiException(HttpStatus.NOT_FOUND, "Mensaje no encontrado")
        message.isRead = true
        return messages.saveAndFlush(message).toResponse()
    }

    private fun requireAdmin(user: CurrentUser) {
        if (user.role != UserRole.ADMIN) {
            throw ApiException(HttpStatus.FORBIDDEN, "Solo el administrador puede ver los mensajes")
        }
    }
}

private fun ContactMessageEntity.toResponse() = ContactMessageResponse(
    id = id!!,
    name = senderName,
    email = senderEmail,
    subject = subject,
    message = body,
    read = isRead,
    createdAt = createdAt
)
