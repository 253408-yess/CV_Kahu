package com.upchiapas.kahu.appointments

import com.upchiapas.kahu.common.CurrentUserProvider
import com.upchiapas.kahu.domain.entity.AppointmentStatus
import jakarta.validation.Valid
import java.time.LocalDate
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/appointments")
class AppointmentController(
    private val service: AppointmentService,
    private val currentUser: CurrentUserProvider
) {

    @PostMapping
    fun create(@Valid @RequestBody request: CreateAppointmentRequest): ResponseEntity<AppointmentResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(service.create(currentUser.current(), request))

    @GetMapping
    fun list(
        @RequestParam("date", required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate?,
        @RequestParam("status", required = false) status: AppointmentStatus?
    ): List<AppointmentResponse> = service.list(currentUser.current(), date, status)

    @GetMapping("/availability")
    fun availability(
        @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate
    ): AvailabilityResponse = service.availability(date)

    @GetMapping("/{id}")
    fun get(@PathVariable("id") id: Long): AppointmentResponse = service.get(currentUser.current(), id)

    @PutMapping("/{id}")
    fun update(
        @PathVariable("id") id: Long,
        @Valid @RequestBody request: UpdateAppointmentRequest
    ): AppointmentResponse = service.update(currentUser.current(), id, request)

    @PatchMapping("/{id}/status")
    fun updateStatus(
        @PathVariable("id") id: Long,
        @Valid @RequestBody request: UpdateStatusRequest
    ): AppointmentResponse = service.updateStatus(currentUser.current(), id, request.status!!)
}
