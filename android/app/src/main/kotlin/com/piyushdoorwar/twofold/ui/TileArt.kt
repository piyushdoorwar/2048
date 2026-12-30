package com.piyushdoorwar.twofold.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import com.piyushdoorwar.twofold.ui.theme.Tokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * WB-01: the patterned tiles, drawn from a few shapes on a square of 100 by 100. The web game draws
 * the same ones in web/tiles.js; change both together.
 */
fun DrawScope.drawTile(value: Int) {
    val (base, pattern) = Tokens.tile(value)
    drawRect(base)
    scale(size.width / SIDE, Offset.Zero) {
        when (value) {
            2 -> corners { dot(it, 22f, pattern) }
            4 -> corners { ring(it, 27f, 9f, pattern); dot(it, 11f, pattern) }
            8 -> corners { triangle(it, 36f, pattern) }
            16 -> { corners { dot(it, 15f, pattern) }; SIDES.forEach { dot(it, 15f, pattern) } }
            32 -> turns(4, 45f) { petal(72f, 17f, pattern) }
            64 -> { turns(4, 45f) { petal(72f, 11f, pattern) }; corners { ring(it, 20f, 5f, pattern) } }
            128 -> star(8, 58f, 40f, pattern)
            256 -> {
                ring(CENTRE, 45f, 3f, pattern)
                corners { dot(it, 17f, pattern) }
                turns(8) { dot(Offset(50f, 5f), 3.4f, pattern) }
            }
            512 -> { turns(8) { diamond(pattern) }; corners { dot(it, 13f, pattern) } }
            1024 -> { star(12, 52f, 42f, pattern); corners { ring(it, 13f, 4f, pattern) } }
            2048 -> { star(16, 56f, 43f, pattern); corners { dot(it, 17f, Tokens.TileCorner); dot(it, 9f, Tokens.Sun) } }
            else -> { star(16, 56f, 43f, pattern); corners { dot(it, 19f, Tokens.TileCornerBeyond); dot(it, 10f, Tokens.Sun) } }
        }
        dot(CENTRE, 37f, base) // kept plain, so the number is easy to read
    }
}

private const val SIDE = 100f
private val CENTRE = Offset(50f, 50f)
private val CORNERS = listOf(Offset(0f, 0f), Offset(100f, 0f), Offset(100f, 100f), Offset(0f, 100f))
private val SIDES = listOf(Offset(50f, 0f), Offset(100f, 50f), Offset(50f, 100f), Offset(0f, 50f))

private inline fun corners(draw: (Offset) -> Unit) = CORNERS.forEach(draw)

private inline fun DrawScope.turns(count: Int, from: Float = 0f, crossinline draw: DrawScope.() -> Unit) =
    repeat(count) { k -> rotate(from + 360f * k / count, CENTRE) { draw() } }

private fun DrawScope.dot(at: Offset, radius: Float, color: Color) = drawCircle(color, radius, at)

private fun DrawScope.ring(at: Offset, radius: Float, width: Float, color: Color) =
    drawCircle(color, radius, at, style = Stroke(width))

private fun DrawScope.shape(points: List<Offset>, color: Color) = drawPath(
    Path().apply {
        points.forEachIndexed { k, p -> if (k == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
        close()
    },
    color,
)

private fun DrawScope.triangle(corner: Offset, reach: Float, color: Color) = shape(
    listOf(
        corner,
        corner.copy(x = if (corner.x == 0f) reach else SIDE - reach),
        corner.copy(y = if (corner.y == 0f) reach else SIDE - reach),
    ),
    color,
)

private fun DrawScope.diamond(color: Color) =
    shape(listOf(Offset(50f, -1f), Offset(55.5f, 7f), Offset(50f, 13f), Offset(44.5f, 7f)), color)

private fun DrawScope.petal(reach: Float, width: Float, color: Color) = drawPath(
    Path().apply {
        moveTo(50f, 50f)
        quadraticTo(50f - width, 50f - reach / 2, 50f, 50f - reach)
        quadraticTo(50f + width, 50f - reach / 2, 50f, 50f)
        close()
    },
    color,
)

internal fun DrawScope.star(points: Int, outer: Float, inner: Float, color: Color) = shape(
    List(points * 2) { k ->
        val radius = if (k % 2 == 0) outer else inner
        val angle = PI * k / points - PI / 2
        Offset(50f + radius * cos(angle).toFloat(), 50f + radius * sin(angle).toFloat())
    },
    color,
)
