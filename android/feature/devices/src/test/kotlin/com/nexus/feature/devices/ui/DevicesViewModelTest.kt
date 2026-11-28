package com.nexus.feature.devices.ui

import com.nexus.core.domain.usecase.DeletePairedDeviceUseCase
import com.nexus.core.domain.usecase.ObservePairedDevicesUseCase
import com.nexus.core.domain.usecase.SavePairedDeviceUseCase
import com.nexus.core.domain.usecase.SeedSamplePairedDevicesUseCase
import com.nexus.core.domain.usecase.ToggleDeviceTrustUseCase
import com.nexus.core.model.DevicePlatform
import com.nexus.core.model.TransportType
import com.nexus.core.testing.repository.FakePairedDeviceRepository
import com.nexus.core.testing.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DevicesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakePairedDeviceRepository
    private lateinit var viewModel: DevicesViewModel

    @Before
    fun setup() {
        repository = FakePairedDeviceRepository()
        viewModel = DevicesViewModel(
            observePairedDevicesUseCase = ObservePairedDevicesUseCase(repository),
            savePairedDeviceUseCase = SavePairedDeviceUseCase(repository),
            toggleDeviceTrustUseCase = ToggleDeviceTrustUseCase(repository),
            deletePairedDeviceUseCase = DeletePairedDeviceUseCase(repository),
            seedSamplePairedDevicesUseCase = SeedSamplePairedDevicesUseCase(repository)
        )
    }

    @Test
    fun `when saving blank device name then shows validation error and keeps dialog open`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onOpenCreateDialog()
        viewModel.onEditorNameChanged("   ")
        viewModel.onSaveDevice()

        assertNotNull(viewModel.uiState.value.editorState?.validationError)
        assertTrue(viewModel.uiState.value.allDevices.isEmpty())
    }

    @Test
    fun `when executing CRUD via viewModel then state updates reactively`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        // Create
        viewModel.onOpenCreateDialog()
        viewModel.onEditorNameChanged("MacBook Air M3")
        viewModel.onEditorHostChanged("air-m3.local:9443")
        viewModel.onEditorPlatformChanged(DevicePlatform.MACOS_APPLE_SILICON)
        viewModel.onEditorTransportChanged(TransportType.WIFI)
        viewModel.onSaveDevice()

        assertNull(viewModel.uiState.value.editorState)
        assertEquals(1, viewModel.uiState.value.allDevices.size)
        val created = viewModel.uiState.value.allDevices.single()
        assertEquals("MacBook Air M3", created.name)

        // Update
        viewModel.onOpenEditDialog(created)
        viewModel.onEditorNameChanged("MacBook Pro M3")
        viewModel.onEditorTransportChanged(TransportType.USB)
        viewModel.onSaveDevice()

        val updated = viewModel.uiState.value.allDevices.single()
        assertEquals("MacBook Pro M3", updated.name)
        assertEquals(TransportType.USB, updated.preferredTransport)

        // Toggle trust + filter
        viewModel.onToggleDeviceTrust(updated)
        assertFalse(viewModel.uiState.value.allDevices.single().isTrusted)

        viewModel.onToggleTrustedOnly()
        assertTrue(viewModel.uiState.value.filteredDevices.isEmpty())

        viewModel.onToggleTrustedOnly()
        assertEquals(1, viewModel.uiState.value.filteredDevices.size)

        // Delete
        viewModel.onRequestDelete(updated)
        viewModel.onConfirmDelete()
        assertTrue(viewModel.uiState.value.allDevices.isEmpty())
    }

    @Test
    fun `when seeding samples then populates initial devices and supports search filter`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onSeedSampleDevices()
        assertEquals(2, viewModel.uiState.value.allDevices.size)

        viewModel.onSearchQueryChanged("mini")
        assertEquals(1, viewModel.uiState.value.filteredDevices.size)
        assertTrue(viewModel.uiState.value.filteredDevices.single().name.contains("mini", ignoreCase = true))
    }
}
