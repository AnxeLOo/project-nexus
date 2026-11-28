package com.nexus.feature.devices.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexus.core.domain.usecase.DeletePairedDeviceUseCase
import com.nexus.core.domain.usecase.ObservePairedDevicesUseCase
import com.nexus.core.domain.usecase.SavePairedDeviceUseCase
import com.nexus.core.domain.usecase.SeedSamplePairedDevicesUseCase
import com.nexus.core.domain.usecase.ToggleDeviceTrustUseCase
import com.nexus.core.model.DevicePlatform
import com.nexus.core.model.PairedDevice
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
 * ViewModel responsável pelo gerenciamento CRUD de [PairedDevice] persistidos no Room.
 */
@HiltViewModel
class DevicesViewModel @Inject constructor(
    observePairedDevicesUseCase: ObservePairedDevicesUseCase,
    private val savePairedDeviceUseCase: SavePairedDeviceUseCase,
    private val toggleDeviceTrustUseCase: ToggleDeviceTrustUseCase,
    private val deletePairedDeviceUseCase: DeletePairedDeviceUseCase,
    private val seedSamplePairedDevicesUseCase: SeedSamplePairedDevicesUseCase
) : ViewModel() {

    private data class LocalScreenControls(
        val searchQuery: String = "",
        val trustedOnly: Boolean = false,
        val editorState: DeviceEditorState? = null,
        val devicePendingDelete: PairedDevice? = null,
        val feedbackMessage: String? = null
    )

    private val controls = MutableStateFlow(LocalScreenControls())

    val uiState: StateFlow<DevicesUiState> = combine(
        observePairedDevicesUseCase(),
        controls
    ) { devices, local ->
        val query = local.searchQuery.trim()
        val filtered = devices.filter { device ->
            val matchesTrust = !local.trustedOnly || device.isTrusted
            val matchesQuery = query.isEmpty() ||
                device.name.contains(query, ignoreCase = true) ||
                device.hostAddress.contains(query, ignoreCase = true) ||
                device.platform.displayName.contains(query, ignoreCase = true)
            matchesTrust && matchesQuery
        }

        DevicesUiState(
            isLoading = false,
            allDevices = devices,
            filteredDevices = filtered,
            searchQuery = local.searchQuery,
            trustedOnly = local.trustedOnly,
            editorState = local.editorState,
            devicePendingDelete = local.devicePendingDelete,
            feedbackMessage = local.feedbackMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DevicesUiState()
    )

    fun onSearchQueryChanged(query: String) {
        controls.update { it.copy(searchQuery = query) }
    }

    fun onToggleTrustedOnly() {
        controls.update { it.copy(trustedOnly = !it.trustedOnly) }
    }

    fun onOpenCreateDialog() {
        controls.update {
            it.copy(
                editorState = DeviceEditorState(),
                feedbackMessage = null
            )
        }
    }

    fun onOpenEditDialog(device: PairedDevice) {
        controls.update {
            it.copy(
                editorState = DeviceEditorState(
                    editingDeviceId = device.id,
                    name = device.name,
                    hostAddress = device.hostAddress,
                    platform = device.platform,
                    preferredTransport = device.preferredTransport,
                    isTrusted = device.isTrusted
                ),
                feedbackMessage = null
            )
        }
    }

    fun onDismissEditor() {
        controls.update { it.copy(editorState = null) }
    }

    fun onEditorNameChanged(name: String) {
        controls.update { current ->
            current.copy(
                editorState = current.editorState?.copy(name = name, validationError = null)
            )
        }
    }

    fun onEditorHostChanged(hostAddress: String) {
        controls.update { current ->
            current.copy(
                editorState = current.editorState?.copy(hostAddress = hostAddress)
            )
        }
    }

    fun onEditorPlatformChanged(platform: DevicePlatform) {
        controls.update { current ->
            current.copy(
                editorState = current.editorState?.copy(platform = platform)
            )
        }
    }

    fun onEditorTransportChanged(transport: TransportType) {
        controls.update { current ->
            current.copy(
                editorState = current.editorState?.copy(preferredTransport = transport)
            )
        }
    }

    fun onEditorTrustedChanged(isTrusted: Boolean) {
        controls.update { current ->
            current.copy(
                editorState = current.editorState?.copy(isTrusted = isTrusted)
            )
        }
    }

    fun onSaveDevice() {
        val editor = controls.value.editorState ?: return
        if (editor.name.isBlank()) {
            controls.update {
                it.copy(editorState = editor.copy(validationError = "Informe o nome do computador Mac."))
            }
            return
        }

        viewModelScope.launch {
            runCatching {
                savePairedDeviceUseCase(
                    existingId = editor.editingDeviceId,
                    name = editor.name,
                    platform = editor.platform,
                    hostAddress = editor.hostAddress,
                    preferredTransport = editor.preferredTransport,
                    isTrusted = editor.isTrusted
                )
            }.onSuccess { saved ->
                val message = if (editor.isEditing) {
                    "Dispositivo \"${saved.name}\" atualizado no Room."
                } else {
                    "Dispositivo \"${saved.name}\" salvo no Room."
                }
                controls.update { it.copy(editorState = null, feedbackMessage = message) }
            }.onFailure { error ->
                controls.update {
                    it.copy(
                        editorState = editor.copy(
                            validationError = error.message ?: "Erro ao salvar dispositivo."
                        )
                    )
                }
            }
        }
    }

    fun onToggleDeviceTrust(device: PairedDevice) {
        viewModelScope.launch {
            val nextTrust = !device.isTrusted
            toggleDeviceTrustUseCase(deviceId = device.id, isTrusted = nextTrust)
            val statusText = if (nextTrust) "confiável" else "revogado"
            controls.update {
                it.copy(feedbackMessage = "\"${device.name}\" marcado como $statusText.")
            }
        }
    }

    fun onRequestDelete(device: PairedDevice) {
        controls.update { it.copy(devicePendingDelete = device) }
    }

    fun onDismissDeleteDialog() {
        controls.update { it.copy(devicePendingDelete = null) }
    }

    fun onConfirmDelete() {
        val target = controls.value.devicePendingDelete ?: return
        viewModelScope.launch {
            deletePairedDeviceUseCase(target.id)
            controls.update {
                it.copy(
                    devicePendingDelete = null,
                    feedbackMessage = "Dispositivo \"${target.name}\" excluído do Room."
                )
            }
        }
    }

    fun onSeedSampleDevices() {
        viewModelScope.launch {
            seedSamplePairedDevicesUseCase()
            controls.update {
                it.copy(feedbackMessage = "Dispositivos de exemplo inseridos no Room.")
            }
        }
    }

    fun onFeedbackConsumed() {
        controls.update { it.copy(feedbackMessage = null) }
    }
}
