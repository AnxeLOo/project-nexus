package com.nexus.core.domain.repository

import com.nexus.core.model.PairedDevice
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de domínio para operações CRUD sobre dispositivos pareados
 * (implementado via Room Persistence Library na camada Data).
 */
interface PairedDeviceRepository {
    fun observePairedDevices(): Flow<List<PairedDevice>>
    suspend fun getDeviceById(deviceId: String): PairedDevice?
    suspend fun insertDevice(device: PairedDevice)
    suspend fun updateDevice(device: PairedDevice)
    suspend fun updateTrustStatus(deviceId: String, isTrusted: Boolean)
    suspend fun deleteDevice(deviceId: String)
    suspend fun countDevices(): Int
}
