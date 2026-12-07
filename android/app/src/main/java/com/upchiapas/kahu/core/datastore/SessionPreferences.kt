package com.upchiapas.kahu.core.datastore

import com.upchiapas.kahu.features.auth.domain.model.User

/**
 * Abstracción de preferencias locales (DIP).
 * Permite cambiar SharedPreferences por Jetpack DataStore sin tocar ViewModels ni UseCases.
 */
interface SessionPreferences {
    fun saveUser(user: User)
    fun getSavedUser(): User?
    fun saveAccessToken(token: String)
    fun getAccessToken(): String?
    fun clearSession()
    fun isBiometricEnabled(): Boolean
    fun setBiometricEnabled(enabled: Boolean)
    fun isNotificationsEnabled(): Boolean
    fun setNotificationsEnabled(enabled: Boolean)
}
