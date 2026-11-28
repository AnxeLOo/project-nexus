package com.nexus.core.database.repository

import com.nexus.core.domain.repository.AppPreferencesRepository
import com.nexus.core.domain.repository.NexusOverviewRepository
import com.nexus.core.domain.repository.PairedDeviceRepository
import com.nexus.core.domain.repository.UserProfilePreferencesRepository
import com.nexus.core.model.ConnectionState
import com.nexus.core.model.NexusOverview
import com.nexus.core.model.NexusSubsystemStatus
import com.nexus.core.model.SubsystemType
import com.nexus.core.model.ThemePreference
import com.nexus.core.model.TransportType
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Implementação persistente de [NexusOverviewRepository] que unifica os três mecanismos
 * de armazenamento local do Nexus:
 * - **SharedPreferences** ([UserProfilePreferencesRepository]): nome, tema, dicas e contador.
 * - **Preferences DataStore** ([AppPreferencesRepository]): transporte preferencial.
 * - **Room** ([PairedDeviceRepository]): contagem reativa de dispositivos pareados.
 */
@Singleton
class PersistentNexusOverviewRepository @Inject constructor(
    private val userProfileRepository: UserProfilePreferencesRepository,
    private val appPreferencesRepository: AppPreferencesRepository,
    private val pairedDeviceRepository: PairedDeviceRepository
) : NexusOverviewRepository {

    private val defaultSubsystems = listOf(
        NexusSubsystemStatus(
            type = SubsystemType.CAMERA_HUB,
            title = "Camera Hub",
            subtitle = "Camera2 H.264 & Controles Manuais",
            phaseLabel = "Fase 2"
        ),
        NexusSubsystemStatus(
            type = SubsystemType.SCREEN_HUB,
            title = "Screen Hub",
            subtitle = "MediaProjection & Controle Remoto",
            phaseLabel = "Fase 2"
        ),
        NexusSubsystemStatus(
            type = SubsystemType.FILE_HUB,
            title = "File Hub",
            subtitle = "Transferência TCP/TLS & SHA-256",
            phaseLabel = "Fase 1"
        ),
        NexusSubsystemStatus(
            type = SubsystemType.CLIPBOARD_HUB,
            title = "Clipboard Hub",
            subtitle = "Área de Transferência Sincronizada",
            phaseLabel = "Fase 1"
        ),
        NexusSubsystemStatus(
            type = SubsystemType.DEVICE_HUB,
            title = "Device Hub",
            subtitle = "mDNS, Pareamento & Room Local",
            phaseLabel = "Fase 1"
        )
    )

    override fun observeOverview(): Flow<NexusOverview> = combine(
        userProfileRepository.observeUserProfile(),
        appPreferencesRepository.observeAppPreferences(),
        pairedDeviceRepository.observePairedDevices()
    ) { profile, appPrefs, devices ->
        NexusOverview(
            appVersion = "0.2.0-persistence",
            protocolVersion = 1,
            connectionState = ConnectionState.DISCONNECTED,
            preferredTransport = appPrefs.preferredTransport,
            supportedTransports = TransportType.entries,
            subsystems = defaultSubsystems,
            themePreference = profile.themePreference,
            userName = profile.userName,
            appLaunchCount = profile.appLaunchCount,
            pairedDevicesCount = devices.size,
            showArchitectureTips = profile.showArchitectureTips
        )
    }

    override suspend fun updateThemePreference(preference: ThemePreference) {
        userProfileRepository.updateThemePreference(preference)
    }

    override suspend fun updatePreferredTransport(transportType: TransportType) {
        appPreferencesRepository.updatePreferredTransport(transportType)
    }
}
