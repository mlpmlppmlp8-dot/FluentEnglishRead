package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Obsidian Neon Editorial Palette
val MidnightObsidian = Color(0xFF0A0D14)
val DeepSlate = Color(0xFF111622)
val ElevatedSlate = Color(0xFF182032)
val GlassBorder = Color(0xFF28344E)

val ElectricCyan = Color(0xFF22D3EE)
val DeepCyanContainer = Color(0xFF0E3A4A)
val SolarAmber = Color(0xFFFBBF24)
val DeepAmberContainer = Color(0xFF42310B)
val ElectricLime = Color(0xFFA3E635)
val DeepLimeContainer = Color(0xFF263B0C)
val NeonCoral = Color(0xFFFB7185)
val DeepCoralContainer = Color(0xFF4A1525)

val IceWhite = Color(0xFFF1F5F9)
val SoftSteel = Color(0xFF94A3B8)
val MutedSlate = Color(0xFF64748B)

// Warm Daylight Paper Mode for comfortable long-form reading
val PaperCream = Color(0xFFFAF6EE)
val PaperSurface = Color(0xFFF2ECE1)
val PaperInk = Color(0xFF1C1B18)
val PaperSecondaryInk = Color(0xFF5C584F)
val PaperDivider = Color(0xFFE3DACB)

enum class HighlightColor(
    val key: String,
    val labelZh: String,
    val swatch: Color,
    val darkBg: Color,
    val paperBg: Color
) {
    AMBER(
        key = "AMBER",
        labelZh = "暖金",
        swatch = SolarAmber,
        darkBg = Color(0x55FBBF24),
        paperBg = Color(0x70FDE047)
    ),
    CYAN(
        key = "CYAN",
        labelZh = "电青",
        swatch = ElectricCyan,
        darkBg = Color(0x4D22D3EE),
        paperBg = Color(0x6667E8F9)
    ),
    LIME(
        key = "LIME",
        labelZh = "荧光绿",
        swatch = ElectricLime,
        darkBg = Color(0x4DA3E635),
        paperBg = Color(0x66BEF264)
    ),
    CORAL(
        key = "CORAL",
        labelZh = "霓虹粉",
        swatch = NeonCoral,
        darkBg = Color(0x4DFB7185),
        paperBg = Color(0x66FDA4AF)
    );

    companion object {
        fun fromKey(key: String): HighlightColor =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: AMBER
    }
}
