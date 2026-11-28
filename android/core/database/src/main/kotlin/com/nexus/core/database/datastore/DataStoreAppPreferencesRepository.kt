package com.nexus.core.database.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.nexus.core.common.coroutines.Dispatcher
import com.nexus.core.common.coroutines.NexusDispatchers
import com.nexus.core.domain.repository.AppPreferencesRepository
import com.nexus.core.model.AppPreferences
import com.nexus.core.model.StreamResolution
import com.nexus.core.model.TransportType
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Implementação assíncrona de [AppPreferencesRepository] utilizando Preferences DataStore,
 * Kotlin Coroutines e Flow para persistência não bloqueante de configurações operacionais.
 */
@Singleton
class DataStoreAppPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    @Dispatcher(NexusDispatchers.IO) private val ioDispatcher: CoroutineDispatcher
) : AppPreferencesRepository {

    override fun observeAppPreferences(): Flow<AppPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val transport = preferences[NexusDataStoreKeys.PREFERRED_TRANSPORT]
                ?.let { stored -> TransportType.entries.firstOrNull { it.name == stored } }
                ?: TransportType.WIFI

            val resolution = preferences[NexusDataStoreKeys.PREFERRED_STREAM_RESOLUTION]
                ?.let { stored -> StreamResolution.entries.firstOrNull { it.name == stored } }
                ?: StreamResolution.FHD_1080P

            AppPreferences(
                preferredTransport = transport,
                autoReconnect = preferences[NexusDataStoreKeys.AUTO_RECONNECT] ?: true,
                clipboardSyncEnabled = preferences[NexusDataStoreKeys.CLIPBOARD_SYNC_ENABLED] ?: false,
                preferredStreamResolution = resolution
            )
        }
        .distinctUntilChanged()
        .flowOn(ioDispatcher)

    override suspend fun updatePreferredTransport(transportType: TransportType) {
        withContext(ioDispatcher) {
            dataStore.edit { prefs ->
                prefs[NexusDataStoreKeys.PREFERRED_TRANSPORT] = transportType.name
            }
        }
    }

    override suspend fun updateAutoReconnect(enabled: Boolean) {
        withContext(ioDispatcher) {
            dataStore.edit { prefs ->
                prefs[NexusDataStoreKeys.AUTO_RECONNECT] = enabled
            }
        }
    }

    override suspend fun updateClipboardSyncEnabled(enabled: Boolean) {
        withContext(ioDispatcher) {
            dataStore.edit { prefs ->
                prefs[NexusDataStoreKeys.CLIPBOARD_SYNC_ENABLED] = enabled
            }
        }
    }

    override suspend fun updatePreferredStreamResolution(resolution: StreamResolution) {
        withContext(ioDispatcher) {
            dataStore.edit { prefs ->
                prefs[NexusDataStoreKeys.PREFERRED_STREAM_RESOLUTION] = resolution.name
            }
        }
    }
}
