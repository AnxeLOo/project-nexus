package com.nexus.feature.settings.ui

import com.nexus.core.domain.usecase.ObserveAppPreferencesUseCase
import com.nexus.core.domain.usecase.ObserveUserProfileUseCase
import com.nexus.core.domain.usecase.SelectPreferredTransportUseCase
import com.nexus.core.domain.usecase.UpdateAutoReconnectUseCase
import com.nexus.core.domain.usecase.UpdateClipboardSyncUseCase
import com.nexus.core.domain.usecase.UpdateShowArchitectureTipsUseCase
import com.nexus.core.domain.usecase.UpdateStreamResolutionUseCase
import com.nexus.core.domain.usecase.UpdateThemePreferenceUseCase
import com.nexus.core.domain.usecase.UpdateUserNameUseCase
import com.nexus.core.model.StreamResolution
import com.nexus.core.model.ThemePreference
import com.nexus.core.model.TransportType
import com.nexus.core.testing.repository.FakeAppPreferencesRepository
import com.nexus.core.testing.repository.FakeNexusOverviewRepository
import com.nexus.core.testing.repository.FakeUserProfilePreferencesRepository
import com.nexus.core.testing.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var userProfileRepo: FakeUserProfilePreferencesRepository
    private lateinit var appPrefsRepo: FakeAppPreferencesRepository
    private lateinit var overviewRepo: FakeNexusOverviewRepository
    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setup() {
        userProfileRepo = FakeUserProfilePreferencesRepository()
        appPrefsRepo = FakeAppPreferencesRepository()
        overviewRepo = FakeNexusOverviewRepository()

        viewModel = SettingsViewModel(
            observeUserProfileUseCase = ObserveUserProfileUseCase(userProfileRepo),
            observeAppPreferencesUseCase = ObserveAppPreferencesUseCase(appPrefsRepo),
            updateUserNameUseCase = UpdateUserNameUseCase(userProfileRepo),
            updateThemePreferenceUseCase = UpdateThemePreferenceUseCase(overviewRepo),
            updateShowArchitectureTipsUseCase = UpdateShowArchitectureTipsUseCase(userProfileRepo),
            selectPreferredTransportUseCase = SelectPreferredTransportUseCase(overviewRepo),
            updateAutoReconnectUseCase = UpdateAutoReconnectUseCase(appPrefsRepo),
            updateClipboardSyncUseCase = UpdateClipboardSyncUseCase(appPrefsRepo),
            updateStreamResolutionUseCase = UpdateStreamResolutionUseCase(appPrefsRepo)
        )
    }

    @Test
    fun `when updating SharedPreferences and DataStore settings then uiState reflects changes`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        // SharedPreferences
        viewModel.onUserNameDraftChanged("Ângelo Barbosa")
        assertTrue(viewModel.uiState.value.hasUnsavedUserName)
        viewModel.onSaveUserName()
        assertEquals("Ângelo Barbosa", viewModel.uiState.value.persistedUserName)
        assertFalse(viewModel.uiState.value.hasUnsavedUserName)

        viewModel.onShowArchitectureTipsChanged(false)
        assertFalse(viewModel.uiState.value.showArchitectureTips)

        // DataStore
        viewModel.onAutoReconnectChanged(false)
        viewModel.onClipboardSyncChanged(true)
        viewModel.onStreamResolutionSelected(StreamResolution.UHD_4K)

        val state = viewModel.uiState.value
        assertFalse(state.autoReconnect)
        assertTrue(state.clipboardSyncEnabled)
        assertEquals(StreamResolution.UHD_4K, state.preferredStreamResolution)

        // Composite overview delegates
        viewModel.onThemePreferenceSelected(ThemePreference.DARK)
        viewModel.onPreferredTransportSelected(TransportType.USB)
        val updatedOverview = overviewRepo.observeOverview().first()
        assertEquals(ThemePreference.DARK, updatedOverview.themePreference)
        assertEquals(TransportType.USB, updatedOverview.preferredTransport)
    }
}
