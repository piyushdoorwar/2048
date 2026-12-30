package com.piyushdoorwar.twofold.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/** The button icons, as the web game draws them: lines on a square of 24 by 24. */
enum class LineIcon(val lines: String) {
    UNDO("M8 4 3 9l5 5M3.5 9H14a6.5 6.5 0 0 1 0 13H9"),
    NEW("M12 4v16M4 12h16"),
    SOUND_ON("M4 9.5v5h4l5 4.5V5L8 9.5zM16.5 9a4.5 4.5 0 0 1 0 6M19 6a9 9 0 0 1 0 12"),
    SOUND_OFF("M4 9.5v5h4l5 4.5V5L8 9.5zM17 9.5l5 5M22 9.5l-5 5"),
    HELP("M8 9a4 4 0 1 1 5.6 3.7c-1 .5-1.6 1.2-1.6 2.3M12 19.5v.01"),
}

@Composable
fun LineIconView(icon: LineIcon, color: Color) {
    val path = remember(icon) { PathParser().parsePathString(icon.lines).toPath() }
    Canvas(Modifier.size(24.dp)) {
        scale(size.width / 24f, Offset.Zero) {
            drawPath(path, color, style = Stroke(2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
