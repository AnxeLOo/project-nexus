package com.nexus.feature.settings.ui

import com.nexus.core.model.StreamResolution
import com.nexus.core.model.ThemePreference
import com.nexus.core.model.TransportType
import com.nexus.core.model.UserProfilePreferences

/**
 * Estado imutável da tela de Ajustes, unindo dados reativos de
 * **SharedPreferences** (perfil/tema/dicas/contador) e **Preferences DataStore**
 * (transporte, reconexão automática, clipboard e resolução de streaming).
 */
data class SettingsUiState(
    val isLoading: Boolean = true,
    // SharedPreferences (Property Delegates)
    val persistedUserName: String = UserProfilePreferences.DEFAULT_USER_NAME,
    val userNameDraft: String = UserProfilePreferences.DEFAULT_USER_NAME,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val showArchitectureTips: Boolean = true,
    val appLaunchCount: Int = 0,
    // Preferences DataStore (Coroutines + Flow)
    val preferredTransport: TransportType = TransportType.WIFI,
    val autoReconnect: Boolean = true,
    val clipboardSyncEnabled: Boolean = false,
    val preferredStreamResolution: StreamResolution = StreamResolution.FHD_1080P,
    val feedbackMessage: String? = null
) {
    val hasUnsavedUserName: Boolean
        get() = userNameDraft.trim() != persistedUserName
}
