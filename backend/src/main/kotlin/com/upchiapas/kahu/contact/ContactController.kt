package com.upchiapas.kahu.contact

import com.upchiapas.kahu.common.CurrentUserProvider
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/contact")
class ContactController(
    private val service: ContactService,
    private val currentUser: CurrentUserProvider
) {

    // Datos de la clínica. No necesita sesión.
    @GetMapping
    fun clinicInfo(): ClinicInfoResponse = service.clinicInfo()

    // Envía el formulario de Contáctame. Requiere sesión (CLIENT o ADMIN).
    @PostMapping
    fun send(@Valid @RequestBody request: ContactRequest): ResponseEntity<ContactSentResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(service.send(currentUser.current(), request))

    // Bandeja del administrador.
    @GetMapping("/messages")
    fun list(
        @RequestParam("unread", required = false, defaultValue = "false") unread: Boolean
    ): List<ContactMessageResponse> = service.list(currentUser.current(), unread)

    @PatchMapping("/messages/{id}/read")
    fun markRead(@PathVariable("id") id: Long): ContactMessageResponse =
        service.markRead(currentUser.current(), id)
}
