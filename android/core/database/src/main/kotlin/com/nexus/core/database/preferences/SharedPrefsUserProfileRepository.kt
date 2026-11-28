package com.nexus.core.database.preferences

import com.nexus.core.common.coroutines.Dispatcher
import com.nexus.core.common.coroutines.NexusDispatchers
import com.nexus.core.domain.repository.UserProfilePreferencesRepository
import com.nexus.core.model.ThemePreference
import com.nexus.core.model.UserProfilePreferences
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

/**
 * Implementação de [UserProfilePreferencesRepository] respaldada por [NexusSharedPreferences].
 * Todas as operações de leitura/escrita executam em [NexusDispatchers.IO].
 */
@Singleton
class SharedPrefsUserProfileRepository @Inject constructor(
    private val sharedPreferences: NexusSharedPreferences,
    @Dispatcher(NexusDispatchers.IO) private val ioDispatcher: CoroutineDispatcher
) : UserProfilePreferencesRepository {

    override fun observeUserProfile(): Flow<UserProfilePreferences> =
        sharedPreferences.observeProfile().flowOn(ioDispatcher)

    override suspend fun updateUserName(userName: String) {
        withContext(ioDispatcher) {
            sharedPreferences.userName = userName
        }
    }

    override suspend fun updateThemePreference(preference: ThemePreference) {
        withContext(ioDispatcher) {
            sharedPreferences.themePreference = preference
        }
    }

    override suspend fun updateShowArchitectureTips(enabled: Boolean) {
        withContext(ioDispatcher) {
            sharedPreferences.showArchitectureTips = enabled
        }
    }

    override suspend fun incrementAppLaunchCount(): Int = withContext(ioDispatcher) {
        val nextCount = sharedPreferences.appLaunchCount + 1
        sharedPreferences.appLaunchCount = nextCount
        nextCount
    }
}
