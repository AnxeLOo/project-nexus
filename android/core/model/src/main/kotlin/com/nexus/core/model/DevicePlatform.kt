package com.nexus.core.model

/**
 * Plataformas desktop suportadas para pareamento local com o Nexus Android.
 */
enum class DevicePlatform(val displayName: String, val badgeLabel: String) {
    MACOS_APPLE_SILICON(displayName = "macOS • Apple Silicon", badgeLabel = "Apple Silicon"),
    MACOS_INTEL(displayName = "macOS • Intel", badgeLabel = "Intel Mac"),
    MACOS_OTHER(displayName = "macOS", badgeLabel = "macOS")
}
