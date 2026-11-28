package com.nexus.core.database.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.nexus.core.model.StreamResolution
import com.nexus.core.model.TransportType
import java.io.File
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class DataStoreAppPreferencesRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `when preferences are updated then DataStore persists and emits updated values via Flow`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val dataStoreFile = File(tempFolder.newFolder(), "test_app_prefs.preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { dataStoreFile }
        )
        val repository = DataStoreAppPreferencesRepository(
            dataStore = dataStore,
            ioDispatcher = dispatcher
        )

        val initial = repository.observeAppPreferences().first()
        assertEquals(TransportType.WIFI, initial.preferredTransport)
        assertTrue(initial.autoReconnect)
        assertFalse(initial.clipboardSyncEnabled)
        assertEquals(StreamResolution.FHD_1080P, initial.preferredStreamResolution)

        repository.updatePreferredTransport(TransportType.USB)
        repository.updateAutoReconnect(false)
        repository.updateClipboardSyncEnabled(true)
        repository.updatePreferredStreamResolution(StreamResolution.UHD_4K)

        val updated = repository.observeAppPreferences().first()
        assertEquals(TransportType.USB, updated.preferredTransport)
        assertFalse(updated.autoReconnect)
        assertTrue(updated.clipboardSyncEnabled)
        assertEquals(StreamResolution.UHD_4K, updated.preferredStreamResolution)
    }
}
