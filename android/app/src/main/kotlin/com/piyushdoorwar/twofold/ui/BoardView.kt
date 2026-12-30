package com.piyushdoorwar.twofold.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import com.piyushdoorwar.twofold.game.Board
import com.piyushdoorwar.twofold.game.Direction
import com.piyushdoorwar.twofold.ui.theme.GameType
import com.piyushdoorwar.twofold.ui.theme.Tokens
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** Labels for the board's accessibility actions (A11Y-02). */
data class MoveLabels(val up: String, val down: String, val left: String, val right: String)

@Composable
fun BoardView(
    side: Dp,
    tiles: List<TileUi>,
    hints: Map<Int, Direction>,
    refused: Refused?,
    description: String,
    moveLabels: MoveLabels,
    reducedMotion: Boolean,
    onMove: (Direction) -> Unit,
) {
    val currentOnMove by rememberUpdatedState(onMove)
    val gap = side * Tokens.GAP
    val cell = (side - gap * (Board.SIZE + 1)) / Board.SIZE
    val tileShape = RoundedCornerShape(gap * Tokens.TILE_RADIUS)
    val boardShape = RoundedCornerShape(gap * Tokens.BOARD_RADIUS)

    // GM-04: a refused move pushes the tiles that way and lets them spring back. With motion off, the edge lights up.
    val push = remember { Animatable(0f) }
    var edge by remember { mutableStateOf(false) }
    val before = remember { refused?.count }
    LaunchedEffect(refused?.count) {
        if (refused == null || refused.count == before) return@LaunchedEffect
        if (reducedMotion) {
            edge = true
            delay(Tokens.EDGE_MS)
            edge = false
        } else {
            push.snapTo(0f)
            push.animateTo(1f, tween(Tokens.REFUSE_MS * 35 / 100))
            push.animateTo(0f, tween(Tokens.REFUSE_MS * 65 / 100))
        }
    }
    val pushPx = with(LocalDensity.current) { cell.toPx() } * Tokens.REFUSE_PUSH
    Box(
        Modifier
            .size(side)
            .clip(boardShape)
            .background(Tokens.Grout)
            .then(if (edge) Modifier.border(gap / 2, Tokens.Sun, boardShape) else Modifier)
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
            .padding(gap),
    ) {
        for (row in 0 until Board.SIZE) {
            for (col in 0 until Board.SIZE) {
                Box(Modifier.offset((cell + gap) * col, (cell + gap) * row).size(cell).clip(tileShape).background(Tokens.Empty))
            }
        }
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                translationX = (refused?.direction?.dCol ?: 0) * push.value * pushPx
                translationY = (refused?.direction?.dRow ?: 0) * push.value * pushPx
            },
        ) {
            for (tile in tiles) {
                key(tile.id) { MovingTile(tile, side, cell, gap, tileShape, hints[tile.id].takeIf { !tile.ghost }, reducedMotion) }
            }
        }
    }
}

@Composable
private fun MovingTile(tile: TileUi, side: Dp, cell: Dp, gap: Dp, shape: RoundedCornerShape, hint: Direction?, reducedMotion: Boolean) {
    val density = LocalDensity.current
    val step = with(density) { (cell + gap).toPx() }
    val nudge = with(density) { cell.toPx() } * Tokens.HINT_NUDGE

    // UI-03 / IN-04: slides retarget to the newest state; reduced motion snaps.
    val slide by animateIntOffsetAsState(
        targetValue = IntOffset((step * tile.col).roundToInt(), (step * tile.row).roundToInt()),
        animationSpec = if (reducedMotion) snap() else tween(Tokens.SLIDE_MS, easing = FastOutSlowInEasing),
        label = "slide",
    )
    // A merged tile keeps its old number until the other one has reached it, then doubles and pops.
    var shown by remember { mutableIntStateOf(tile.value) }
    val scale = remember { Animatable(if (tile.isNew && !reducedMotion) 0f else 1f) }
    var gone by remember { mutableStateOf(false) }
    LaunchedEffect(tile.value, tile.popGeneration, tile.ghost) {
        if (reducedMotion) {
            shown = tile.value
            gone = tile.ghost
            scale.snapTo(1f)
        } else if (tile.ghost) {
            delay(Tokens.SLIDE_MS.toLong())
            gone = true
        } else if (shown != tile.value) {
            scale.snapTo(1f)
            delay(Tokens.SLIDE_MS.toLong())
            shown = tile.value
            scale.animateTo(Tokens.POP_SCALE, tween(Tokens.POP_MS * 2 / 5))
            scale.animateTo(1f, tween(Tokens.POP_MS * 3 / 5))
        } else if (scale.value < 1f) {
            delay(Tokens.SLIDE_MS.toLong())
            scale.animateTo(1f, tween(Tokens.NEW_MS, easing = FastOutSlowInEasing))
        }
    }
    if (gone) return

    // GM-11: a small nudge toward the neighbour this tile can merge with.
    val lean = if (hint != null && !reducedMotion) {
        rememberInfiniteTransition(label = "hint").animateFloat(
            initialValue = 0f,
            targetValue = nudge,
            animationSpec = infiniteRepeatable(tween(Tokens.HINT_MS), RepeatMode.Reverse),
            label = "lean",
        )
    } else {
        null
    }
    TileFace(
        shown,
        side,
        Modifier
            .zIndex(if (tile.ghost) 0f else 1f)
            .offset { slide }
            .size(cell)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                translationX = (hint?.dCol ?: 0) * (lean?.value ?: 0f)
                translationY = (hint?.dRow ?: 0) * (lean?.value ?: 0f)
            }
            .clip(shape),
    )
}

/** One tile, standing still. */
@Composable
fun TileFace(value: Int, boardSize: Dp, modifier: Modifier) {
    val fontSize = with(LocalDensity.current) { (boardSize * Tokens.numberSize(value)).toSp() }
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) { drawTile(value) }
        Text(
            text = value.toString(),
            style = GameType.Number.copy(fontSize = fontSize, lineHeight = fontSize),
            color = Tokens.tile(value).number,
            maxLines = 1,
            softWrap = false,
        )
    }
}
