package com.nexus.core.database.room

import com.nexus.core.common.coroutines.Dispatcher
import com.nexus.core.common.coroutines.NexusDispatchers
import com.nexus.core.domain.repository.PairedDeviceRepository
import com.nexus.core.model.PairedDevice
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Implementação de [PairedDeviceRepository] utilizando [PairedDeviceDao] (Room).
 * Executa consultas reativas e mutações CRUD exclusivamente fora da main thread.
 */
@Singleton
class RoomPairedDeviceRepository @Inject constructor(
    private val dao: PairedDeviceDao,
    @Dispatcher(NexusDispatchers.IO) private val ioDispatcher: CoroutineDispatcher
) : PairedDeviceRepository {

    override fun observePairedDevices(): Flow<List<PairedDevice>> = dao.observeAll()
        .map { entities -> entities.map(PairedDeviceEntity::toDomain) }
        .flowOn(ioDispatcher)

    override suspend fun getDeviceById(deviceId: String): PairedDevice? =
        withContext(ioDispatcher) {
            dao.getById(deviceId)?.toDomain()
        }

    override suspend fun insertDevice(device: PairedDevice) {
        withContext(ioDispatcher) {
            dao.insert(device.toEntity())
        }
    }

    override suspend fun updateDevice(device: PairedDevice) {
        withContext(ioDispatcher) {
            dao.update(device.toEntity())
        }
    }

    override suspend fun updateTrustStatus(deviceId: String, isTrusted: Boolean) {
        withContext(ioDispatcher) {
            dao.updateTrustStatus(deviceId = deviceId, isTrusted = isTrusted)
        }
    }

    override suspend fun deleteDevice(deviceId: String) {
        withContext(ioDispatcher) {
            dao.deleteById(deviceId)
        }
    }

    override suspend fun countDevices(): Int = withContext(ioDispatcher) {
        dao.count()
    }
}
