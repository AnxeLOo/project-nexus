package com.nexus.core.domain.usecase

import com.nexus.core.domain.repository.UserProfilePreferencesRepository
import com.nexus.core.model.UserProfilePreferences
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveUserProfileUseCase @Inject constructor(
    private val repository: UserProfilePreferencesRepository
) {
    operator fun invoke(): Flow<UserProfilePreferences> = repository.observeUserProfile()
}

class UpdateUserNameUseCase @Inject constructor(
    private val repository: UserProfilePreferencesRepository
) {
    suspend operator fun invoke(rawName: String) {
        val sanitized = rawName.trim().ifBlank { UserProfilePreferences.DEFAULT_USER_NAME }
        repository.updateUserName(sanitized)
    }
}

class UpdateShowArchitectureTipsUseCase @Inject constructor(
    private val repository: UserProfilePreferencesRepository
) {
    suspend operator fun invoke(enabled: Boolean) {
        repository.updateShowArchitectureTips(enabled)
    }
}

class RecordAppLaunchUseCase @Inject constructor(
    private val repository: UserProfilePreferencesRepository
) {
    suspend operator fun invoke(): Int = repository.incrementAppLaunchCount()
}
