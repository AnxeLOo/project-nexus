package com.nexus.core.domain.repository

import com.nexus.core.model.ThemePreference
import com.nexus.core.model.UserProfilePreferences
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de domínio para preferências simples de perfil e interface
 * (implementado via SharedPreferences com property delegates na camada Data).
 */
interface UserProfilePreferencesRepository {
    fun observeUserProfile(): Flow<UserProfilePreferences>
    suspend fun updateUserName(userName: String)
    suspend fun updateThemePreference(preference: ThemePreference)
    suspend fun updateShowArchitectureTips(enabled: Boolean)
    suspend fun incrementAppLaunchCount(): Int
}
