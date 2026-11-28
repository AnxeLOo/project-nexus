package com.nexus.core.database.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

/**
 * Chaves tipadas do Preferences DataStore para configurações operacionais do Nexus.
 */
object NexusDataStoreKeys {
    const val DATASTORE_FILE_NAME = "nexus_app_preferences.preferences_pb"

    val PREFERRED_TRANSPORT = stringPreferencesKey("preferred_transport")
    val AUTO_RECONNECT = booleanPreferencesKey("auto_reconnect")
    val CLIPBOARD_SYNC_ENABLED = booleanPreferencesKey("clipboard_sync_enabled")
    val PREFERRED_STREAM_RESOLUTION = stringPreferencesKey("preferred_stream_resolution")
}
