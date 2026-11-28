package com.nexus.core.domain.usecase

import com.nexus.core.domain.repository.AppPreferencesRepository
import com.nexus.core.model.AppPreferences
import com.nexus.core.model.StreamResolution
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveAppPreferencesUseCase @Inject constructor(
    private val repository: AppPreferencesRepository
) {
    operator fun invoke(): Flow<AppPreferences> = repository.observeAppPreferences()
}

class UpdateAutoReconnectUseCase @Inject constructor(
    private val repository: AppPreferencesRepository
) {
    suspend operator fun invoke(enabled: Boolean) {
        repository.updateAutoReconnect(enabled)
    }
}

class UpdateClipboardSyncUseCase @Inject constructor(
    private val repository: AppPreferencesRepository
) {
    suspend operator fun invoke(enabled: Boolean) {
        repository.updateClipboardSyncEnabled(enabled)
    }
}

class UpdateStreamResolutionUseCase @Inject constructor(
    private val repository: AppPreferencesRepository
) {
    suspend operator fun invoke(resolution: StreamResolution) {
        repository.updatePreferredStreamResolution(resolution)
    }
}
