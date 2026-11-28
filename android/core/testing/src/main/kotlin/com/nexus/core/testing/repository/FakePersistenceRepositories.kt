package com.nexus.core.testing.repository

import com.nexus.core.domain.repository.AppPreferencesRepository
import com.nexus.core.domain.repository.PairedDeviceRepository
import com.nexus.core.domain.repository.UserProfilePreferencesRepository
import com.nexus.core.model.AppPreferences
import com.nexus.core.model.PairedDevice
import com.nexus.core.model.StreamResolution
import com.nexus.core.model.ThemePreference
import com.nexus.core.model.TransportType
import com.nexus.core.model.UserProfilePreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakeUserProfilePreferencesRepository(
    initial: UserProfilePreferences = UserProfilePreferences()
) : UserProfilePreferencesRepository {

    private val state = MutableStateFlow(initial)

    override fun observeUserProfile(): Flow<UserProfilePreferences> = state.asStateFlow()

    override suspend fun updateUserName(userName: String) {
        state.update { it.copy(userName = userName) }
    }

    override suspend fun updateThemePreference(preference: ThemePreference) {
        state.update { it.copy(themePreference = preference) }
    }

    override suspend fun updateShowArchitectureTips(enabled: Boolean) {
        state.update { it.copy(showArchitectureTips = enabled) }
    }

    override suspend fun incrementAppLaunchCount(): Int {
        var next = 0
        state.update {
            next = it.appLaunchCount + 1
            it.copy(appLaunchCount = next)
        }
        return next
    }
}

class FakeAppPreferencesRepository(
    initial: AppPreferences = AppPreferences()
) : AppPreferencesRepository {

    private val state = MutableStateFlow(initial)

    override fun observeAppPreferences(): Flow<AppPreferences> = state.asStateFlow()

    override suspend fun updatePreferredTransport(transportType: TransportType) {
        state.update { it.copy(preferredTransport = transportType) }
    }

    override suspend fun updateAutoReconnect(enabled: Boolean) {
        state.update { it.copy(autoReconnect = enabled) }
    }

    override suspend fun updateClipboardSyncEnabled(enabled: Boolean) {
        state.update { it.copy(clipboardSyncEnabled = enabled) }
    }

    override suspend fun updatePreferredStreamResolution(resolution: StreamResolution) {
        state.update { it.copy(preferredStreamResolution = resolution) }
    }
}

class FakePairedDeviceRepository(
    initialDevices: List<PairedDevice> = emptyList()
) : PairedDeviceRepository {

    private val state = MutableStateFlow(initialDevices)

    override fun observePairedDevices(): Flow<List<PairedDevice>> = state.asStateFlow()

    override suspend fun getDeviceById(deviceId: String): PairedDevice? =
        state.value.firstOrNull { it.id == deviceId }

    override suspend fun insertDevice(device: PairedDevice) {
        state.update { current ->
            (current.filterNot { it.id == device.id } + device)
                .sortedByDescending { it.lastSeenAtEpochMs }
        }
    }

    override suspend fun updateDevice(device: PairedDevice) {
        state.update { current ->
            current.map { if (it.id == device.id) device else it }
                .sortedByDescending { it.lastSeenAtEpochMs }
        }
    }

    override suspend fun updateTrustStatus(deviceId: String, isTrusted: Boolean) {
        state.update { current ->
            current.map { if (it.id == deviceId) it.copy(isTrusted = isTrusted) else it }
        }
    }

    override suspend fun deleteDevice(deviceId: String) {
        state.update { current -> current.filterNot { it.id == deviceId } }
    }

    override suspend fun countDevices(): Int = state.value.size
}
