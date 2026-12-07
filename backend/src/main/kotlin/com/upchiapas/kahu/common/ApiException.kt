package com.upchiapas.kahu.common

import org.springframework.http.HttpStatus

// Error de negocio con el código HTTP que debe devolver la API.
class ApiException(val status: HttpStatus, message: String) : RuntimeException(message)
