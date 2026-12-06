package com.upchiapas.kahu.features.auth.domain.usecase

/** Validaciones de login y registro. Devuelven { campo -> mensaje }; vacío = todo correcto. */
object AuthValidator {

    private val EMAIL = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun validateLogin(email: String, password: String): Map<String, String> = buildMap {
        if (email.isBlank()) put("email", "Escribe tu correo")
        else if (!EMAIL.matches(email.trim())) put("email", "El correo no tiene un formato válido")
        if (password.isEmpty()) put("password", "Escribe tu contraseña")
    }

    fun validateRegister(
        name: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String
    ): Map<String, String> = buildMap {
        if (name.trim().length < 3) put("name", "Escribe tu nombre completo")
        if (!EMAIL.matches(email.trim())) put("email", "El correo no tiene un formato válido")
        if (phone.trim().length < 7) put("phone", "Escribe un teléfono válido")
        if (password.length < 6) put("password", "La contraseña debe tener al menos 6 caracteres")
        if (confirmPassword != password) put("confirmPassword", "Las contraseñas no coinciden")
    }
}
