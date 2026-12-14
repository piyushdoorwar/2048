package com.piyushdoorwar.twofold.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.piyushdoorwar.twofold.game.Board
import com.piyushdoorwar.twofold.game.Direction
import com.piyushdoorwar.twofold.game.Swipe
import com.piyushdoorwar.twofold.ui.theme.Tokens
import kotlin.math.roundToInt

/** Labels for the board's accessibility actions (A11Y-02). */
data class MoveLabels(val up: String, val down: String, val left: String, val right: String)

@Composable
fun BoardView(
    tiles: List<TileUi>,
    hints: Map<Int, Direction>,
    description: String,
    moveLabels: MoveLabels,
    reducedMotion: Boolean,
    onMove: (Direction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnMove by rememberUpdatedState(onMove)
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(Tokens.BoardShape)
            .background(Tokens.Panel)
            // IN-01: the dominant axis of a drag of at least 24 dp decides the move.
            .pointerInput(Unit) {
                val threshold = Swipe.THRESHOLD_DP.dp.toPx()
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var last = down.position
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        last = change.position
                        if (!change.pressed) break
                        change.consume()
                    }
                    Swipe.classify(last.x - down.position.x, last.y - down.position.y, threshold)
                        ?.let { currentOnMove(it) }
                }
            }
            // A11Y-01 / A11Y-02: one description for the board and four move actions.
            .clearAndSetSemantics {
                contentDescription = description
                customActions = listOf(
                    CustomAccessibilityAction(moveLabels.up) { currentOnMove(Direction.UP); true },
                    CustomAccessibilityAction(moveLabels.down) { currentOnMove(Direction.DOWN); true },
                    CustomAccessibilityAction(moveLabels.left) { currentOnMove(Direction.LEFT); true },
                    CustomAccessibilityAction(moveLabels.right) { currentOnMove(Direction.RIGHT); true },
                )
            }
            .padding(Tokens.Gap),
    ) {
        val cell = (maxWidth - Tokens.Gap * (Board.SIZE - 1)) / Board.SIZE
        for (row in 0 until Board.SIZE) {
            for (col in 0 until Board.SIZE) {
                Box(
                    Modifier
                        .offset(x = (cell + Tokens.Gap) * col, y = (cell + Tokens.Gap) * row)
                        .size(cell)
                        .clip(Tokens.TileShape)
                        .background(Tokens.Cell),
                )
            }
        }
        for (tile in tiles) {
            key(tile.id) {
                TileView(tile, cell, hints[tile.id].takeIf { !tile.ghost }, reducedMotion)
            }
        }
    }
}

@Composable
private fun TileView(tile: TileUi, cell: Dp, hint: Direction?, reducedMotion: Boolean) {
    val density = LocalDensity.current
    val step = with(density) { (cell + Tokens.Gap).toPx() }
    val cellPx = with(density) { cell.toPx() }
    val target = IntOffset((step * tile.col).roundToInt(), (step * tile.row).roundToInt())

    // UI-03 / IN-04: slides retarget to the newest state; reduced motion snaps.
    val slide by animateIntOffsetAsState(
        targetValue = target,
        animationSpec = if (reducedMotion) snap() else tween(Tokens.SLIDE_MS),
        label = "slide",
    )
    val alpha by animateFloatAsState(
        targetValue = if (tile.ghost) 0f else 1f,
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 60, delayMillis = Tokens.SLIDE_MS),
        label = "ghost",
    )
    val scale = remember { Animatable(if (tile.isNew && !reducedMotion) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (scale.value < 1f) scale.animateTo(1f, tween(Tokens.NEW_MS, delayMillis = Tokens.SLIDE_MS / 2))
    }
    LaunchedEffect(tile.popGeneration) {
        if (tile.popGeneration > 0 && !reducedMotion) {
            scale.snapTo(1f)
            scale.animateTo(Tokens.POP_SCALE, tween(Tokens.POP_MS / 2))
            scale.animateTo(1f, tween(Tokens.POP_MS / 2))
        }
    }

    // GM-11: a small nudge toward the neighbour this tile can merge with.
    val nudge = if (hint != null && !reducedMotion) {
        val transition = rememberInfiniteTransition(label = "hint")
        val fraction by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(Tokens.HINT_MS / 2), RepeatMode.Reverse),
            label = "hintFraction",
        )
        val distance = cellPx * Tokens.HINT_NUDGE * fraction
        IntOffset((hint.dCol * distance).roundToInt(), (hint.dRow * distance).roundToInt())
    } else {
        IntOffset.Zero
    }

    val colors = Tokens.tile(tile.value)
    val fontSize = with(density) { (cell * Tokens.tileTextFraction(tile.value)).toSp() }
    Box(
        Modifier
            .offset { slide + nudge }
            .size(cell)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                this.alpha = alpha
            }
            .clip(Tokens.TileShape)
            .background(colors.background),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = tile.value.toString(),
            color = colors.text,
            fontSize = fontSize,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            softWrap = false,
        )
    }
}
