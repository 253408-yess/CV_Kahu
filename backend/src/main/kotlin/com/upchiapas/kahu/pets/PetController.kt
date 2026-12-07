package com.upchiapas.kahu.pets

import com.upchiapas.kahu.common.CurrentUserProvider
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/pets")
class PetController(
    private val service: PetService,
    private val currentUser: CurrentUserProvider
) {

    @GetMapping
    fun list(@RequestParam("query", required = false) query: String?): List<PetResponse> =
        service.list(currentUser.current(), query)

    @GetMapping("/{id}")
    fun get(@PathVariable("id") id: Long): PetResponse =
        service.get(currentUser.current(), id)

    @PostMapping
    fun create(@Valid @RequestBody request: CreatePetRequest): ResponseEntity<PetResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(service.create(currentUser.current(), request))

    @PutMapping("/{id}")
    fun update(
        @PathVariable("id") id: Long,
        @Valid @RequestBody request: UpdatePetRequest
    ): PetResponse = service.update(currentUser.current(), id, request)

    @DeleteMapping("/{id}")
    fun delete(@PathVariable("id") id: Long): ResponseEntity<Void> {
        service.delete(currentUser.current(), id)
        return ResponseEntity.noContent().build()
    }
}
