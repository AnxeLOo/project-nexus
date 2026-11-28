package com.nexus.core.database.preferences

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.nexus.core.model.ThemePreference
import com.nexus.core.model.UserProfilePreferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class SharedPrefsUserProfileRepositoryTest {

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(NexusSharedPreferences.PREFS_FILE_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun `when preferences are written via delegates then values persist across new instances`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val rawPrefs = context.getSharedPreferences(
            NexusSharedPreferences.PREFS_FILE_NAME,
            Context.MODE_PRIVATE
        )
        val firstRepo = SharedPrefsUserProfileRepository(
            sharedPreferences = NexusSharedPreferences(rawPrefs),
            ioDispatcher = dispatcher
        )

        val initial = firstRepo.observeUserProfile().first()
        assertEquals(UserProfilePreferences.DEFAULT_USER_NAME, initial.userName)
        assertEquals(ThemePreference.SYSTEM, initial.themePreference)
        assertEquals(0, initial.appLaunchCount)

        firstRepo.updateUserName("Ângelo Barbosa")
        firstRepo.updateThemePreference(ThemePreference.DARK)
        firstRepo.updateShowArchitectureTips(false)
        assertEquals(1, firstRepo.incrementAppLaunchCount())
        assertEquals(2, firstRepo.incrementAppLaunchCount())

        // Simula reinicialização criando uma nova instância de wrapper e repositório
        val reloadedRepo = SharedPrefsUserProfileRepository(
            sharedPreferences = NexusSharedPreferences(rawPrefs),
            ioDispatcher = dispatcher
        )
        val restored = reloadedRepo.observeUserProfile().first()
        assertEquals("Ângelo Barbosa", restored.userName)
        assertEquals(ThemePreference.DARK, restored.themePreference)
        assertFalse(restored.showArchitectureTips)
        assertEquals(2, restored.appLaunchCount)
    }
}
