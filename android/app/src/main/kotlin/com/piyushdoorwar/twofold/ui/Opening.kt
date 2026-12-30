package com.piyushdoorwar.twofold.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.piyushdoorwar.twofold.game.Direction
import com.piyushdoorwar.twofold.game.GameEngine
import com.piyushdoorwar.twofold.ui.theme.Tokens
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max

/**
 * UI-11: 2 and 2 make 4, and so on to 2048, whose sunburst uncovers the board. The web game plays the
 * same one in web/intro.js; change both together.
 */
@Composable
fun Opening(onMerge: (Int) -> Unit, onEnd: () -> Unit) {
    val merged by rememberUpdatedState(onMerge)
    val end by rememberUpdatedState(onEnd)
    var value by remember { mutableIntStateOf(2) }
    var from by remember { mutableStateOf<Direction?>(SIDES[0]) }
    val near = remember { Animatable(0f) } // the coming tile, from 0, far away, to 1, arrived
    val pop = remember { Animatable(1f) }
    val burst = remember { Animatable(0f) } // up to 1 behind the tile, up to 2 over everything
    val away = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        delay(SPLASH_FADES_MS)
        coroutineScope {
            SLIDES.forEachIndexed { k, millis ->
                from = SIDES[k % SIDES.size]
                near.snapTo(0f)
                near.animateTo(1f, tween(millis, easing = FastOutLinearInEasing))
                from = null
                value *= 2
                merged(value)
                val last = value == GameEngine.WIN_VALUE
                launch {
                    pop.snapTo(1f)
                    pop.animateTo(if (last) 1.3f else 1.12f, tween(if (last) 170 else 50))
                    pop.animateTo(1f, tween(if (last) 250 else 70))
                }
            }
            burst.animateTo(1f, tween(600, easing = CubicBezierEasing(0.2f, 0.9f, 0.4f, 1f)))
            launch { away.animateTo(1f, tween(400, easing = LinearEasing)) }
            burst.animateTo(2f, tween(400, easing = FastOutLinearInEasing))
        }
        end()
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = 1f - ((away.value - 0.55f) / 0.45f).coerceIn(0f, 1f) }
            .background(Tokens.Floor)
            // A tap ends it, and is used up by that.
            .pointerInput(Unit) { awaitEachGesture { awaitFirstDown().consume(); end() } }
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        val tile = minOf(minOf(maxWidth, maxHeight) * 0.38f, 220.dp)
        val shape = RoundedCornerShape(tile * 0.08f)
        Canvas(Modifier.fillMaxSize()) {
            val grown = burst.value
            if (grown <= 0f) return@Canvas
            // Behind the tile it is a little wider than the screen's shorter side; then it covers the corners.
            val small = size.minDimension * 0.62f
            val radius = small * grown.coerceAtMost(1f) + (max(size.width, size.height) * 1.3f - small) * (grown - 1f).coerceAtLeast(0f)
            repeat(RAYS) { k ->
                drawArc(
                    color = if (k % 2 == 0) Tokens.Sun else Tokens.Rays,
                    startAngle = -30f * (1f - grown) + 360f * k / RAYS,
                    sweepAngle = 360f / RAYS,
                    useCenter = true,
                    topLeft = center - Offset(radius, radius),
                    size = Size(radius * 2, radius * 2),
                )
            }
        }
        TileFace(
            value,
            tile * 4.2f,
            Modifier.size(tile).graphicsLayer {
                val gone = (away.value * 1.5f).coerceAtMost(1f)
                scaleX = pop.value * (1f + 1.4f * gone)
                scaleY = scaleX
                alpha = 1f - gone
                // The very first 2 slides in as well, from the other side.
                if (value == 2) translationX = size.width * FAR * (1f - near.value)
            }.clip(shape),
        )
        from?.let { side ->
            TileFace(
                value,
                tile * 4.2f,
                Modifier.size(tile).graphicsLayer {
                    translationX = side.dCol * size.width * FAR * (1f - near.value)
                    translationY = side.dRow * size.height * FAR * (1f - near.value)
                    alpha = 0.4f + 0.6f * near.value
                }.clip(shape),
            )
        }
    }
}

private val SLIDES = listOf(300, 170, 150, 135, 120, 110, 100, 90, 85, 80)
private val SIDES = listOf(Direction.LEFT, Direction.UP, Direction.RIGHT, Direction.DOWN)
/** The system splash is still fading when the first frame is drawn, and would hide the first merge. */
private const val SPLASH_FADES_MS = 300L
private const val FAR = 2.2f
private const val RAYS = 24
