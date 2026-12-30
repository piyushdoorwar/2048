package com.piyushdoorwar.twofold.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import com.piyushdoorwar.twofold.ui.theme.Tokens

// UI-09: the sun with a face, as the web game draws it in web/tiles.js. Change both together.
private const val AWAKE = "M40 36v13M60 36v13M36 59q14 15 28 0"
private const val OUT = "M34 37l11 11M45 37l-11 11M55 37l11 11M66 37l-11 11M39 65q11 -9 22 0"
private val MIDDLE = Offset(50f, 50f)
private val SunSize = Modifier.padding(vertical = 4.dp).size(124.dp)

private fun line(lines: String): Path = PathParser().parsePathString(lines).toPath()

/** `pale` goes from 0, in full colour, to 1. */
private fun DrawScope.drawSun(face: Path, turned: Float, pale: Float) = scale(size.width / 100f, Offset.Zero) {
    rotate(turned, MIDDLE) { star(12, 49f, 38f, lerp(Tokens.Rays, Tokens.PaleRays, pale)) }
    drawCircle(lerp(Tokens.Sun, Tokens.PaleFace, pale), 35f, MIDDLE)
    drawPath(face, Tokens.FaceLine, style = Stroke(6.5f, cap = StrokeCap.Round))
}

/** It pops up, and its rays keep turning. */
@Composable
fun HappySun(reducedMotion: Boolean) {
    val face = remember { line(AWAKE) }
    val grown = remember { Animatable(if (reducedMotion) 1f else 0.4f) }
    LaunchedEffect(Unit) { grown.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)) }
    val turned = if (reducedMotion) {
        0f
    } else {
        val turn by rememberInfiniteTransition(label = "rays").animateFloat(
            0f, 360f, infiniteRepeatable(tween(14_000, easing = LinearEasing), RepeatMode.Restart), label = "turn",
        )
        turn
    }
    Canvas(SunSize.graphicsLayer { scaleX = grown.value; scaleY = grown.value }) { drawSun(face, turned, 0f) }
}

/** It drops in happy, lands, tips over and is out. */
@Composable
fun FallenSun(reducedMotion: Boolean) {
    val awake = remember { line(AWAKE) }
    val out = remember { line(OUT) }
    val still = if (reducedMotion) 1f else 0f
    val fall = remember { Animatable(still) }
    val squash = remember { Animatable(0f) }
    val tip = remember { Animatable(still) }
    val pale = remember { Animatable(still) }
    LaunchedEffect(Unit) {
        if (reducedMotion) return@LaunchedEffect
        fall.animateTo(1f, tween(300, easing = FastOutLinearInEasing))
        squash.animateTo(1f, tween(60))
        squash.animateTo(0f, tween(130))
        pale.animateTo(1f, tween(120))
        tip.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
    }
    Canvas(
        SunSize.graphicsLayer {
            transformOrigin = TransformOrigin(0.5f, 0.9f)
            translationY = -90.dp.toPx() * (1f - fall.value)
            alpha = (fall.value * 3f).coerceAtMost(1f)
            scaleX = 1f + 0.12f * squash.value
            scaleY = 1f - 0.14f * squash.value
            rotationZ = 14f * tip.value
        },
    ) { drawSun(if (pale.value > 0f) out else awake, 0f, pale.value) }
}
