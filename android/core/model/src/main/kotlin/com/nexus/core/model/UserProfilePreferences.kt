package com.nexus.core.model

/**
 * Preferências simples de perfil e interface persistidas localmente via SharedPreferences.
 */
data class UserProfilePreferences(
    val userName: String = DEFAULT_USER_NAME,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val showArchitectureTips: Boolean = true,
    val appLaunchCount: Int = 0
) {
    companion object {
        const val DEFAULT_USER_NAME: String = "Usuário Nexus"
    }
}
