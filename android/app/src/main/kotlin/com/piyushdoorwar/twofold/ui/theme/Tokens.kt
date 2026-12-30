package com.piyushdoorwar.twofold.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** DESIGN.md tokens, shared with the web game. Composables take colours, shapes and sizes from here only (UI-02). */
object Tokens {
    val Floor = Color(0xFF0E3B36)
    val Grout = Color(0xFF08292A)
    val Empty = Color(0xFF14504A)
    val Line = Color(0xFF2F6F67)
    val Paper = Color(0xFFF2F7F4)
    val Soft = Color(0xFFA9CFC7)
    val Faint = Color(0xFF6FA59B)
    val Ink = Color(0xFF12302C)
    val Sun = Color(0xFFF6C945)

    val ButtonShape = RoundedCornerShape(10.dp)
    val DialogShape = RoundedCornerShape(16.dp)
    val Outline = 1.5.dp
    val MaxBoard = 600.dp
    val ScreenPadding = 16.dp
    val Space = 16.dp
    val ButtonHeight = 60.dp

    /** Parts of the board's width. */
    const val GAP = 0.024f
    const val TILE_RADIUS = 0.8f
    const val BOARD_RADIUS = 1.6f

    const val SLIDE_MS = 110
    const val NEW_MS = 160
    const val POP_MS = 180
    const val POP_SCALE = 1.14f
    const val REFUSE_MS = 200
    const val REFUSE_PUSH = 0.09f
    const val EDGE_MS = 250L
    const val GAIN_MS = 700
    const val HINT_MS = 900
    const val HINT_NUDGE = 0.06f

    /** UI-09: the sun, happy and out of the game. */
    val Rays = Color(0xFFDC4B34)
    val FaceLine = Color(0xFF14161F)
    val PaleRays = Faint
    val PaleFace = Color(0xFFCBE5D8)

    data class TileColors(val base: Color, val pattern: Color, val number: Color)

    private val White = Color(0xFFFFFFFF)
    private val Night = Color(0xFF14161F)
    val TileCorner = Night
    val TileCornerBeyond = Color(0xFF1B3C9C)

    fun tile(value: Int): TileColors = when (value) {
        2 -> TileColors(Color(0xFFEAF1EC), Color(0xFFC3D9CD), Color(0xFF163B36))
        4 -> TileColors(Color(0xFFCBE5D8), Color(0xFF8CC4AA), Color(0xFF163B36))
        8 -> TileColors(Sun, Color(0xFFDE9A12), Color(0xFF33240A))
        16 -> TileColors(Color(0xFFF28C38), Color(0xFFC75A14), Color(0xFF2B1406))
        32 -> TileColors(Color(0xFFDC4B34), Color(0xFF9E2418), White)
        64 -> TileColors(Color(0xFFA81F31), Color(0xFFF28C38), White)
        128 -> TileColors(Color(0xFF2C74DB), Color(0xFF134394), White)
        256 -> TileColors(TileCornerBeyond, Color(0xFF79B4FF), White)
        512 -> TileColors(Color(0xFF5D2B87), Color(0xFFE6A0E8), White)
        1024 -> TileColors(Night, Sun, Sun)
        2048 -> TileColors(Sun, Color(0xFFDC4B34), Night)
        else -> TileColors(White, Color(0xFFDC4B34), Night)
    }

    /** A11Y-04: the number's size, as a part of the board, by how many digits it has. */
    fun numberSize(value: Int): Float = when (value.toString().length) {
        1 -> 0.115f
        2 -> 0.11f
        3 -> 0.086f
        4 -> 0.063f
        5 -> 0.052f
        else -> 0.045f
    }
}
