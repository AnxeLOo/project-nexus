package com.nexus.core.model

/**
 * Resoluções padrão disponíveis para streaming de câmera/tela via WebRTC.
 */
enum class StreamResolution(val label: String, val detail: String) {
    HD_720P(label = "720p HD", detail = "1280×720 • 60 fps"),
    FHD_1080P(label = "1080p FHD", detail = "1920×1080 • 30 fps"),
    UHD_4K(label = "4K Ultra HD", detail = "3840×2160 • 30 fps")
}
