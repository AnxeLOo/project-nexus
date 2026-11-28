package com.nexus.core.database.room

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nexus.core.model.DevicePlatform
import com.nexus.core.model.PairedDevice
import com.nexus.core.model.TransportType

/**
 * Entidade Room para armazenamento local estruturado dos dispositivos Mac pareados.
 * Isolada na camada Data (`:core:database`) conforme ADR-002 e ADR-006.
 */
@Entity(tableName = "paired_devices")
data class PairedDeviceEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "platform")
    val platform: String,
    @ColumnInfo(name = "host_address")
    val hostAddress: String,
    @ColumnInfo(name = "preferred_transport")
    val preferredTransport: String,
    @ColumnInfo(name = "public_key_fingerprint")
    val publicKeyFingerprint: String,
    @ColumnInfo(name = "is_trusted")
    val isTrusted: Boolean,
    @ColumnInfo(name = "last_seen_at_epoch_ms")
    val lastSeenAtEpochMs: Long,
    @ColumnInfo(name = "created_at_epoch_ms")
    val createdAtEpochMs: Long
)

fun PairedDeviceEntity.toDomain(): PairedDevice = PairedDevice(
    id = id,
    name = name,
    platform = DevicePlatform.entries.firstOrNull { it.name == platform }
        ?: DevicePlatform.MACOS_OTHER,
    hostAddress = hostAddress,
    preferredTransport = TransportType.entries.firstOrNull { it.name == preferredTransport }
        ?: TransportType.WIFI,
    publicKeyFingerprint = publicKeyFingerprint,
    isTrusted = isTrusted,
    lastSeenAtEpochMs = lastSeenAtEpochMs,
    createdAtEpochMs = createdAtEpochMs
)

fun PairedDevice.toEntity(): PairedDeviceEntity = PairedDeviceEntity(
    id = id,
    name = name,
    platform = platform.name,
    hostAddress = hostAddress,
    preferredTransport = preferredTransport.name,
    publicKeyFingerprint = publicKeyFingerprint,
    isTrusted = isTrusted,
    lastSeenAtEpochMs = lastSeenAtEpochMs,
    createdAtEpochMs = createdAtEpochMs
)
