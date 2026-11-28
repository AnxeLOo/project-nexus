package com.nexus.feature.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexus.core.domain.usecase.ObserveAppPreferencesUseCase
import com.nexus.core.domain.usecase.ObserveUserProfileUseCase
import com.nexus.core.domain.usecase.SelectPreferredTransportUseCase
import com.nexus.core.domain.usecase.UpdateAutoReconnectUseCase
import com.nexus.core.domain.usecase.UpdateClipboardSyncUseCase
import com.nexus.core.domain.usecase.UpdateShowArchitectureTipsUseCase
import com.nexus.core.domain.usecase.UpdateStreamResolutionUseCase
import com.nexus.core.domain.usecase.UpdateThemePreferenceUseCase
import com.nexus.core.domain.usecase.UpdateUserNameUseCase
import com.nexus.core.model.StreamResolution
import com.nexus.core.model.ThemePreference
import com.nexus.core.model.TransportType
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel da tela de Ajustes gerenciando persistência local via
 * **SharedPreferences** e **Preferences DataStore** de forma assíncrona.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeUserProfileUseCase: ObserveUserProfileUseCase,
    observeAppPreferencesUseCase: ObserveAppPreferencesUseCase,
    private val updateUserNameUseCase: UpdateUserNameUseCase,
    private val updateThemePreferenceUseCase: UpdateThemePreferenceUseCase,
    private val updateShowArchitectureTipsUseCase: UpdateShowArchitectureTipsUseCase,
    private val selectPreferredTransportUseCase: SelectPreferredTransportUseCase,
    private val updateAutoReconnectUseCase: UpdateAutoReconnectUseCase,
    private val updateClipboardSyncUseCase: UpdateClipboardSyncUseCase,
    private val updateStreamResolutionUseCase: UpdateStreamResolutionUseCase
) : ViewModel() {

    private data class DraftState(
        val userNameDraft: String? = null,
        val feedbackMessage: String? = null
    )

    private val draftState = MutableStateFlow(DraftState())

    val uiState: StateFlow<SettingsUiState> = combine(
        observeUserProfileUseCase(),
        observeAppPreferencesUseCase(),
        draftState
    ) { profile, appPrefs, draft ->
        SettingsUiState(
            isLoading = false,
            persistedUserName = profile.userName,
            userNameDraft = draft.userNameDraft ?: profile.userName,
            themePreference = profile.themePreference,
            showArchitectureTips = profile.showArchitectureTips,
            appLaunchCount = profile.appLaunchCount,
            preferredTransport = appPrefs.preferredTransport,
            autoReconnect = appPrefs.autoReconnect,
            clipboardSyncEnabled = appPrefs.clipboardSyncEnabled,
            preferredStreamResolution = appPrefs.preferredStreamResolution,
            feedbackMessage = draft.feedbackMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun onUserNameDraftChanged(value: String) {
        draftState.update { it.copy(userNameDraft = value) }
    }

    fun onSaveUserName() {
        val toSave = uiState.value.userNameDraft
        viewModelScope.launch {
            updateUserNameUseCase(toSave)
            draftState.update {
                it.copy(
                    userNameDraft = null,
                    feedbackMessage = "Nome salvo em SharedPreferences."
                )
            }
        }
    }

    fun onThemePreferenceSelected(preference: ThemePreference) {
        viewModelScope.launch {
            updateThemePreferenceUseCase(preference)
        }
    }

    fun onShowArchitectureTipsChanged(enabled: Boolean) {
        viewModelScope.launch {
            updateShowArchitectureTipsUseCase(enabled)
        }
    }

    fun onPreferredTransportSelected(transportType: TransportType) {
        viewModelScope.launch {
            selectPreferredTransportUseCase(transportType)
        }
    }

    fun onAutoReconnectChanged(enabled: Boolean) {
        viewModelScope.launch {
            updateAutoReconnectUseCase(enabled)
        }
    }

    fun onClipboardSyncChanged(enabled: Boolean) {
        viewModelScope.launch {
            updateClipboardSyncUseCase(enabled)
        }
    }

    fun onStreamResolutionSelected(resolution: StreamResolution) {
        viewModelScope.launch {
            updateStreamResolutionUseCase(resolution)
        }
    }

    fun onFeedbackConsumed() {
        draftState.update { it.copy(feedbackMessage = null) }
    }
}
