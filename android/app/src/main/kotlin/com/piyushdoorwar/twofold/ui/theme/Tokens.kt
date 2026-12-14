package com.piyushdoorwar.twofold.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** DESIGN.md tokens. Composables take colours, shapes and sizes from here only (UI-02). */
object Tokens {
    val Background = Color(0xFF0D0D0D)
    val Panel = Color(0xFF1A1A1A)
    val Panel2 = Color(0xFF242424)
    val Cell = Color(0x0AFFFFFF)
    val Border = Color(0x0FFFFFFF)
    val Accent = Color(0xFF6C63FF)
    val Accent2 = Color(0xFF00D9FF)
    val AccentYellow = Color(0xFFFFD93D)
    val Text = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFA0A0A0)
    val Muted = Color(0xFF666666)

    val BoardShape = RoundedCornerShape(20.dp)
    val TileShape = RoundedCornerShape(12.dp)
    val PillShape = RoundedCornerShape(14.dp)

    val Gap = 10.dp
    val MinTouch = 48.dp
    val MaxWidth = 560.dp
    val ScreenPadding = 16.dp

    const val SLIDE_MS = 110
    const val NEW_MS = 140
    const val POP_MS = 160
    const val POP_SCALE = 1.12f
    const val SCORE_MS = 300
    const val HINT_MS = 900
    const val HINT_NUDGE = 0.06f

    data class TileColors(val background: Color, val text: Color)

    private val Light = Color(0xFFE6E8FF)

    /** The app's own tile ramp (D-03), not the classic palette. */
    fun tile(value: Int): TileColors = when (value) {
        2 -> TileColors(Color(0xFF2A2F4A), Light)
        4 -> TileColors(Color(0xFF353B66), Light)
        8 -> TileColors(Color(0xFF4B44B8), Text)
        16 -> TileColors(Accent, Text)
        32 -> TileColors(Color(0xFF7F5AF0), Text)
        64 -> TileColors(Color(0xFF9B4DFF), Text)
        128 -> TileColors(Color(0xFF0096C7), Text)
        256 -> TileColors(Color(0xFF00B4D8), Background)
        512 -> TileColors(Accent2, Background)
        1024 -> TileColors(Color(0xFFFFC93D), Background)
        2048 -> TileColors(AccentYellow, Background)
        else -> TileColors(Color(0xFFD9465F), Text)
    }

    /** A11Y-04: tile numbers shrink with their digit count to fit the tile. */
    fun tileTextFraction(value: Int): Float = when {
        value < 100 -> 0.45f
        value < 1_000 -> 0.36f
        value < 10_000 -> 0.28f
        else -> 0.22f
    }
}
