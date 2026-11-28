package com.nexus.core.domain.usecase

import com.nexus.core.domain.repository.AppPreferencesRepository
import com.nexus.core.domain.repository.PairedDeviceRepository
import com.nexus.core.domain.repository.UserProfilePreferencesRepository
import com.nexus.core.model.AppPreferences
import com.nexus.core.model.DevicePlatform
import com.nexus.core.model.PairedDevice
import com.nexus.core.model.StreamResolution
import com.nexus.core.model.ThemePreference
import com.nexus.core.model.TransportType
import com.nexus.core.model.UserProfilePreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PersistenceUseCasesTest {

    @Test
    fun `when updating blank user name then falls back to default user name`() = runTest {
        val repo = InMemoryUserProfileRepo()
        val updateUserName = UpdateUserNameUseCase(repo)
        val observeUserProfile = ObserveUserProfileUseCase(repo)

        updateUserName("   ")
        assertEquals(UserProfilePreferences.DEFAULT_USER_NAME, observeUserProfile().first().userName)

        updateUserName("  Ângelo Barbosa  ")
        assertEquals("Ângelo Barbosa", observeUserProfile().first().userName)
    }

    @Test
    fun `when recording app launches then counter increments persistently`() = runTest {
        val repo = InMemoryUserProfileRepo()
        val recordLaunch = RecordAppLaunchUseCase(repo)

        assertEquals(1, recordLaunch())
        assertEquals(2, recordLaunch())
        assertEquals(2, repo.observeUserProfile().first().appLaunchCount)
    }

    @Test
    fun `when updating app preferences then flow emits updated values`() = runTest {
        val repo = InMemoryAppPrefsRepo()
        val observePrefs = ObserveAppPreferencesUseCase(repo)
        val updateAutoReconnect = UpdateAutoReconnectUseCase(repo)
        val updateClipboard = UpdateClipboardSyncUseCase(repo)
        val updateResolution = UpdateStreamResolutionUseCase(repo)

        updateAutoReconnect(false)
        updateClipboard(true)
        updateResolution(StreamResolution.UHD_4K)

        val prefs = observePrefs().first()
        assertFalse(prefs.autoReconnect)
        assertTrue(prefs.clipboardSyncEnabled)
        assertEquals(StreamResolution.UHD_4K, prefs.preferredStreamResolution)
    }

    @Test
    fun `when executing CRUD on paired devices then creates updates toggles trust and deletes`() = runTest {
        val repo = InMemoryPairedDeviceRepo()
        val observeDevices = ObservePairedDevicesUseCase(repo)
        val saveDevice = SavePairedDeviceUseCase(repo)
        val toggleTrust = ToggleDeviceTrustUseCase(repo)
        val deleteDevice = DeletePairedDeviceUseCase(repo)

        val created = saveDevice(
            name = "  MacBook Pro M2  ",
            platform = DevicePlatform.MACOS_APPLE_SILICON,
            hostAddress = "  macbook.local:9443 ",
            preferredTransport = TransportType.WIFI,
            isTrusted = true,
            nowEpochMs = 1_000L
        )
        assertEquals("MacBook Pro M2", created.name)
        assertEquals("macbook.local:9443", created.hostAddress)
        assertEquals(1, observeDevices().first().size)

        val updated = saveDevice(
            existingId = created.id,
            name = "MacBook Studio",
            platform = DevicePlatform.MACOS_APPLE_SILICON,
            hostAddress = "studio.local:9443",
            preferredTransport = TransportType.USB,
            isTrusted = true,
            nowEpochMs = 2_000L
        )
        assertEquals(created.createdAtEpochMs, updated.createdAtEpochMs)
        assertEquals(2_000L, updated.lastSeenAtEpochMs)
        assertEquals("MacBook Studio", observeDevices().first().single().name)

        toggleTrust(created.id, false)
        assertFalse(observeDevices().first().single().isTrusted)

        deleteDevice(created.id)
        assertTrue(observeDevices().first().isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun `when saving device with blank name then throws IllegalArgumentException`() = runTest {
        val saveDevice = SavePairedDeviceUseCase(InMemoryPairedDeviceRepo())
        saveDevice(
            name = "   ",
            platform = DevicePlatform.MACOS_INTEL,
            hostAddress = "imac.local",
            preferredTransport = TransportType.WIFI,
            isTrusted = true
        )
    }

    @Test
    fun `when seeding sample devices then populates only when empty`() = runTest {
        val repo = InMemoryPairedDeviceRepo()
        val seedUseCase = SeedSamplePairedDevicesUseCase(repo)

        seedUseCase(nowEpochMs = 10_000L)
        assertEquals(2, repo.countDevices())

        seedUseCase(nowEpochMs = 20_000L)
        assertEquals(2, repo.countDevices())
    }

    private class InMemoryUserProfileRepo : UserProfilePreferencesRepository {
        private val state = MutableStateFlow(UserProfilePreferences())
        override fun observeUserProfile(): Flow<UserProfilePreferences> = state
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

    private class InMemoryAppPrefsRepo : AppPreferencesRepository {
        private val state = MutableStateFlow(AppPreferences())
        override fun observeAppPreferences(): Flow<AppPreferences> = state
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

    private class InMemoryPairedDeviceRepo : PairedDeviceRepository {
        private val state = MutableStateFlow<List<PairedDevice>>(emptyList())
        override fun observePairedDevices(): Flow<List<PairedDevice>> = state
        override suspend fun getDeviceById(deviceId: String): PairedDevice? =
            state.value.firstOrNull { it.id == deviceId }
        override suspend fun insertDevice(device: PairedDevice) {
            state.update { it.filterNot { item -> item.id == device.id } + device }
        }
        override suspend fun updateDevice(device: PairedDevice) {
            state.update { list -> list.map { if (it.id == device.id) device else it } }
        }
        override suspend fun updateTrustStatus(deviceId: String, isTrusted: Boolean) {
            state.update { list ->
                list.map { if (it.id == deviceId) it.copy(isTrusted = isTrusted) else it }
            }
        }
        override suspend fun deleteDevice(deviceId: String) {
            state.update { list -> list.filterNot { it.id == deviceId } }
        }
        override suspend fun countDevices(): Int = state.value.size
    }
}
