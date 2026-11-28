package com.nexus.feature.devices.ui

import com.nexus.core.model.DevicePlatform
import com.nexus.core.model.PairedDevice
import com.nexus.core.model.TransportType

/**
 * Estado imutável do diálogo de criação/edição de dispositivo pareado (CRUD Room).
 */
data class DeviceEditorState(
    val editingDeviceId: String? = null,
    val name: String = "",
    val hostAddress: String = "",
    val platform: DevicePlatform = DevicePlatform.MACOS_APPLE_SILICON,
    val preferredTransport: TransportType = TransportType.WIFI,
    val isTrusted: Boolean = true,
    val validationError: String? = null
) {
    val isEditing: Boolean get() = editingDeviceId != null
}

/**
 * Estado imutável da tela de Dispositivos Pareados, alimentado reativamente pelo Room.
 */
data class DevicesUiState(
    val isLoading: Boolean = true,
    val allDevices: List<PairedDevice> = emptyList(),
    val filteredDevices: List<PairedDevice> = emptyList(),
    val searchQuery: String = "",
    val trustedOnly: Boolean = false,
    val editorState: DeviceEditorState? = null,
    val devicePendingDelete: PairedDevice? = null,
    val feedbackMessage: String? = null
) {
    val trustedCount: Int get() = allDevices.count { it.isTrusted }
}
