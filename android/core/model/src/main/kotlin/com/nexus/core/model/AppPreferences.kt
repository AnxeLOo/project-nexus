package com.nexus.core.model

/**
 * Configurações operacionais reativas persistidas assincronamente via Preferences DataStore.
 */
data class AppPreferences(
    val preferredTransport: TransportType = TransportType.WIFI,
    val autoReconnect: Boolean = true,
    val clipboardSyncEnabled: Boolean = false,
    val preferredStreamResolution: StreamResolution = StreamResolution.FHD_1080P
)
