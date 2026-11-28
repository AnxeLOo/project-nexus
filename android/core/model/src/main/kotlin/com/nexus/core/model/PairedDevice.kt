package com.nexus.core.model

/**
 * Entidade de domínio pura que representa um computador Mac pareado ao Nexus Android.
 * Sem dependências de Room ou SDK Android (ADR-002 / ADR-006).
 */
data class PairedDevice(
    val id: String,
    val name: String,
    val platform: DevicePlatform,
    val hostAddress: String,
    val preferredTransport: TransportType,
    val publicKeyFingerprint: String,
    val isTrusted: Boolean = true,
    val lastSeenAtEpochMs: Long,
    val createdAtEpochMs: Long
)
