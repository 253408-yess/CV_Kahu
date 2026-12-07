package com.upchiapas.kahu.devices

import com.upchiapas.kahu.common.CurrentUserProvider
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/devices")
class DeviceController(
    private val service: DeviceService,
    private val currentUser: CurrentUserProvider
) {

    @PostMapping
    fun register(@Valid @RequestBody request: RegisterDeviceRequest): ResponseEntity<DeviceResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(service.register(currentUser.current(), request))

    // El token va en la URL (?token=...) porque DELETE no lleva cuerpo de forma confiable.
    @DeleteMapping
    fun unregister(@RequestParam("token") token: String): ResponseEntity<Void> {
        service.unregister(currentUser.current(), token)
        return ResponseEntity.noContent().build()
    }
}
