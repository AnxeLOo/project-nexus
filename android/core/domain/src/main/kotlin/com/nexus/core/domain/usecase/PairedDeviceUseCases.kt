package com.nexus.core.domain.usecase

import com.nexus.core.domain.repository.PairedDeviceRepository
import com.nexus.core.model.DevicePlatform
import com.nexus.core.model.PairedDevice
import com.nexus.core.model.TransportType
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObservePairedDevicesUseCase @Inject constructor(
    private val repository: PairedDeviceRepository
) {
    operator fun invoke(): Flow<List<PairedDevice>> = repository.observePairedDevices()
}

/**
 * Cria ou atualiza um [PairedDevice] aplicando validação de domínio.
 */
class SavePairedDeviceUseCase @Inject constructor(
    private val repository: PairedDeviceRepository
) {
    suspend operator fun invoke(
        existingId: String? = null,
        name: String,
        platform: DevicePlatform,
        hostAddress: String,
        preferredTransport: TransportType,
        isTrusted: Boolean,
        nowEpochMs: Long = System.currentTimeMillis()
    ): PairedDevice {
        val sanitizedName = name.trim()
        require(sanitizedName.isNotEmpty()) { "O nome do dispositivo não pode ficar em branco." }

        val sanitizedHost = hostAddress.trim().ifBlank { "local.nexus.lan" }

        val existing = existingId?.let { repository.getDeviceById(it) }
        return if (existing != null) {
            val updated = existing.copy(
                name = sanitizedName,
                platform = platform,
                hostAddress = sanitizedHost,
                preferredTransport = preferredTransport,
                isTrusted = isTrusted,
                lastSeenAtEpochMs = nowEpochMs
            )
            repository.updateDevice(updated)
            updated
        } else {
            val id = existingId ?: UUID.randomUUID().toString()
            val fingerprint = "SHA256:" + id.replace("-", "").take(12).uppercase()
            val created = PairedDevice(
                id = id,
                name = sanitizedName,
                platform = platform,
                hostAddress = sanitizedHost,
                preferredTransport = preferredTransport,
                publicKeyFingerprint = fingerprint,
                isTrusted = isTrusted,
                lastSeenAtEpochMs = nowEpochMs,
                createdAtEpochMs = nowEpochMs
            )
            repository.insertDevice(created)
            created
        }
    }
}

class ToggleDeviceTrustUseCase @Inject constructor(
    private val repository: PairedDeviceRepository
) {
    suspend operator fun invoke(deviceId: String, isTrusted: Boolean) {
        repository.updateTrustStatus(deviceId = deviceId, isTrusted = isTrusted)
    }
}

class DeletePairedDeviceUseCase @Inject constructor(
    private val repository: PairedDeviceRepository
) {
    suspend operator fun invoke(deviceId: String) {
        repository.deleteDevice(deviceId)
    }
}

/**
 * Popula dispositivos de demonstração no Room caso a tabela esteja vazia,
 * facilitando a validação visual do CRUD e da persistência após reinicialização.
 */
class SeedSamplePairedDevicesUseCase @Inject constructor(
    private val repository: PairedDeviceRepository
) {
    suspend operator fun invoke(nowEpochMs: Long = System.currentTimeMillis()) {
        if (repository.countDevices() > 0) return

        val samples = listOf(
            PairedDevice(
                id = "mac-studio-pro-01",
                name = "MacBook Pro M2 Max",
                platform = DevicePlatform.MACOS_APPLE_SILICON,
                hostAddress = "macbook-pro.local:9443",
                preferredTransport = TransportType.WIFI,
                publicKeyFingerprint = "SHA256:9F4A2C81E0B7",
                isTrusted = true,
                lastSeenAtEpochMs = nowEpochMs - 120_000L,
                createdAtEpochMs = nowEpochMs - 86_400_000L
            ),
            PairedDevice(
                id = "mac-mini-lab-02",
                name = "Mac mini Laboratório",
                platform = DevicePlatform.MACOS_APPLE_SILICON,
                hostAddress = "mac-mini.local:9443",
                preferredTransport = TransportType.USB,
                publicKeyFingerprint = "SHA256:3D71C5A94E22",
                isTrusted = true,
                lastSeenAtEpochMs = nowEpochMs - 3_600_000L,
                createdAtEpochMs = nowEpochMs - 172_800_000L
            )
        )
        samples.forEach { repository.insertDevice(it) }
    }
}
