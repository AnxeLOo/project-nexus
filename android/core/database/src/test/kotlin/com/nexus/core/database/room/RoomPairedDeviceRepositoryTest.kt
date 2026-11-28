package com.nexus.core.database.room

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.nexus.core.model.DevicePlatform
import com.nexus.core.model.PairedDevice
import com.nexus.core.model.TransportType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class RoomPairedDeviceRepositoryTest {

    private lateinit var database: NexusDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, NexusDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `when executing full CRUD on Room repository then create read update and delete succeed`() = runTest {
        val repository = RoomPairedDeviceRepository(
            dao = database.pairedDeviceDao(),
            ioDispatcher = UnconfinedTestDispatcher(testScheduler)
        )

        val macBook = PairedDevice(
            id = "dev-1",
            name = "MacBook Pro M2",
            platform = DevicePlatform.MACOS_APPLE_SILICON,
            hostAddress = "macbook.local:9443",
            preferredTransport = TransportType.WIFI,
            publicKeyFingerprint = "SHA256:AABBCC112233",
            isTrusted = true,
            lastSeenAtEpochMs = 5_000L,
            createdAtEpochMs = 1_000L
        )

        // Create
        repository.insertDevice(macBook)
        assertEquals(1, repository.countDevices())

        // Read (Flow & point lookup)
        val observed = repository.observePairedDevices().first()
        assertEquals(1, observed.size)
        assertEquals("MacBook Pro M2", observed.first().name)
        assertEquals("macbook.local:9443", repository.getDeviceById("dev-1")?.hostAddress)

        // Update
        val renamed = macBook.copy(
            name = "MacBook Studio Ultra",
            preferredTransport = TransportType.USB,
            lastSeenAtEpochMs = 9_000L
        )
        repository.updateDevice(renamed)
        val afterUpdate = repository.getDeviceById("dev-1")
        assertEquals("MacBook Studio Ultra", afterUpdate?.name)
        assertEquals(TransportType.USB, afterUpdate?.preferredTransport)

        // Update trust status
        repository.updateTrustStatus("dev-1", isTrusted = false)
        assertFalse(repository.getDeviceById("dev-1")!!.isTrusted)

        // Delete
        repository.deleteDevice("dev-1")
        assertNull(repository.getDeviceById("dev-1"))
        assertTrue(repository.observePairedDevices().first().isEmpty())
        assertEquals(0, repository.countDevices())
    }
}
