package com.nexus.core.database.preferences

import android.content.SharedPreferences
import com.nexus.core.model.ThemePreference
import com.nexus.core.model.UserProfilePreferences
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Wrapper de [SharedPreferences] utilizando property delegates do Kotlin para
 * armazenar preferências simples de perfil, tema, flags e contador de inicializações.
 */
@Singleton
class NexusSharedPreferences @Inject constructor(
    private val preferences: SharedPreferences
) {
    var userName: String by stringPreference(
        preferences = preferences,
        key = KEY_USER_NAME,
        defaultValue = UserProfilePreferences.DEFAULT_USER_NAME
    )

    var themePreference: ThemePreference by enumPreference(
        preferences = preferences,
        key = KEY_THEME_PREFERENCE,
        defaultValue = ThemePreference.SYSTEM
    )

    var showArchitectureTips: Boolean by booleanPreference(
        preferences = preferences,
        key = KEY_SHOW_ARCHITECTURE_TIPS,
        defaultValue = true
    )

    var appLaunchCount: Int by intPreference(
        preferences = preferences,
        key = KEY_APP_LAUNCH_COUNT,
        defaultValue = 0
    )

    fun snapshot(): UserProfilePreferences = UserProfilePreferences(
        userName = userName,
        themePreference = themePreference,
        showArchitectureTips = showArchitectureTips,
        appLaunchCount = appLaunchCount
    )

    fun observeProfile(): Flow<UserProfilePreferences> = callbackFlow {
        trySend(snapshot())

        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            trySend(snapshot())
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)

        awaitClose {
            preferences.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }.distinctUntilChanged()

    companion object {
        const val PREFS_FILE_NAME = "nexus_user_profile_prefs"
        const val KEY_USER_NAME = "user_name"
        const val KEY_THEME_PREFERENCE = "theme_preference"
        const val KEY_SHOW_ARCHITECTURE_TIPS = "show_architecture_tips"
        const val KEY_APP_LAUNCH_COUNT = "app_launch_count"
    }
}
