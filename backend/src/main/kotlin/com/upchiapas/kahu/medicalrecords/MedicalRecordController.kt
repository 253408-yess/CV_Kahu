package com.upchiapas.kahu.medicalrecords

import com.upchiapas.kahu.common.CurrentUserProvider
import com.upchiapas.kahu.domain.entity.RecordType
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/pets/{petId}/medical-records")
class MedicalRecordController(
    private val service: MedicalRecordService,
    private val currentUser: CurrentUserProvider
) {

    @GetMapping
    fun list(
        @PathVariable("petId") petId: Long,
        @RequestParam("type", required = false) type: RecordType?
    ): List<MedicalRecordResponse> =
        service.listByPet(currentUser.current(), petId, type)

    @PostMapping
    fun create(
        @PathVariable("petId") petId: Long,
        @Valid @RequestBody request: CreateMedicalRecordRequest
    ): ResponseEntity<MedicalRecordResponse> =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(service.create(currentUser.current(), petId, request))
}
