package com.nexus.core.domain.repository

import com.nexus.core.model.AppPreferences
import com.nexus.core.model.StreamResolution
import com.nexus.core.model.TransportType
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de domínio para preferências reativas da aplicação
 * (implementado via Preferences DataStore na camada Data).
 */
interface AppPreferencesRepository {
    fun observeAppPreferences(): Flow<AppPreferences>
    suspend fun updatePreferredTransport(transportType: TransportType)
    suspend fun updateAutoReconnect(enabled: Boolean)
    suspend fun updateClipboardSyncEnabled(enabled: Boolean)
    suspend fun updatePreferredStreamResolution(resolution: StreamResolution)
}
