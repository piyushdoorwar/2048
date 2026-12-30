package com.piyushdoorwar.twofold.ui

import android.os.Build
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piyushdoorwar.twofold.R
import com.piyushdoorwar.twofold.game.Board
import com.piyushdoorwar.twofold.game.BoardDescription
import com.piyushdoorwar.twofold.game.Direction
import com.piyushdoorwar.twofold.game.Swipe
import com.piyushdoorwar.twofold.ui.theme.GameType
import com.piyushdoorwar.twofold.ui.theme.Tokens

@Composable
fun GameScreen(viewModel: GameViewModel) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val view = LocalView.current
    val reducedMotion = rememberReducedMotion()

    // AU-05: system haptics, no vibrate permission; they follow the system setting.
    LaunchedEffect(viewModel) {
        viewModel.haptics.collect { haptic ->
            val constant = when (haptic) {
                Haptic.MOVE -> HapticFeedbackConstants.CLOCK_TICK
                Haptic.REJECT -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    HapticFeedbackConstants.REJECT
                } else {
                    HapticFeedbackConstants.LONG_PRESS
                }
            }
            view.performHapticFeedback(constant)
        }
    }

    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    Box(
        Modifier
            .fillMaxSize()
            .background(Tokens.Floor)
            .onKeyEvent { event ->
                // IN-02: arrow keys and W, A, S, D.
                val direction = when (event.key) {
                    Key.DirectionUp, Key.W -> Direction.UP
                    Key.DirectionDown, Key.S -> Direction.DOWN
                    Key.DirectionLeft, Key.A -> Direction.LEFT
                    Key.DirectionRight, Key.D -> Direction.RIGHT
                    else -> null
                }
                if (direction == null || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                if (ui.opening) viewModel.endOpening() else viewModel.move(direction)
                true
            }
            .focusRequester(focus)
            .focusable()
            .swipes(viewModel::move)
            .safeDrawingPadding()
            .padding(Tokens.ScreenPadding),
        contentAlignment = Alignment.Center,
    ) {
        FittedColumn(
            head = { Header(ui, reducedMotion) },
            foot = {
                Controls(
                    canUndo = ui.canUndo,
                    sound = ui.sound,
                    onUndo = viewModel::undo,
                    onNewGame = viewModel::requestNewGame,
                    onSound = viewModel::toggleSound,
                    onHelp = viewModel::showHowToPlay,
                )
            },
        ) { PlayingBoard(ui, reducedMotion, viewModel::move) }
        GameDialogs(
            dialog = ui.dialog,
            reducedMotion = reducedMotion,
            onKeepGoing = viewModel::keepGoing,
            onNewGame = viewModel::startNewGame,
            onClose = viewModel::closeDialog,
        )
    }
    if (ui.opening && reducedMotion) LaunchedEffect(Unit) { viewModel.endOpening() }
    if (ui.opening && !reducedMotion) Opening(onMerge = viewModel::openingMerge, onEnd = viewModel::endOpening)
}

/** IN-01: a swipe anywhere counts as soon as it is long enough, once. Buttons keep their own touches. */
@Composable
private fun Modifier.swipes(onMove: (Direction) -> Unit): Modifier {
    val current by rememberUpdatedState(onMove)
    return pointerInput(Unit) {
        val threshold = Swipe.THRESHOLD_DP.dp.toPx()
        awaitEachGesture {
            val down = awaitFirstDown()
            var done = false
            while (true) {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) break
                if (done) continue
                val moved = change.position - down.position
                Swipe.classify(moved.x, moved.y, threshold)?.let {
                    done = true
                    current(it)
                }
            }
        }
    }
}

/** UI-04: the board is as wide as it can be while the parts above and below it still fit. */
@Composable
private fun FittedColumn(head: @Composable () -> Unit, foot: @Composable () -> Unit, board: @Composable () -> Unit) {
    SubcomposeLayout { limits ->
        val space = Tokens.Space.roundToPx()
        val widest = minOf(limits.maxWidth, Tokens.MaxBoard.roundToPx())
        fun fit(slot: Int, width: Int, content: @Composable () -> Unit) =
            subcompose(slot, content).map { it.measure(Constraints(minWidth = width, maxWidth = width)) }
        val rest = fit(0, widest, head).sumOf { it.height } + fit(1, widest, foot).sumOf { it.height } + 2 * space
        val side = minOf(widest, limits.maxHeight - rest).coerceAtLeast(0)
        val parts = listOf(fit(2, side, head), fit(3, side, board), fit(4, side, foot))
        val heights = parts.map { part -> part.sumOf { it.height } }
        layout(side, heights.sum() + 2 * space) {
            var y = 0
            parts.forEachIndexed { k, part ->
                part.forEach { it.place(0, y) }
                y += heights[k] + space
            }
        }
    }
}

@Composable
private fun PlayingBoard(ui: GameUiState, reducedMotion: Boolean, onMove: (Direction) -> Unit) {
    val scoreLabel = stringResource(R.string.a11y_board_score, ui.score)
    val rowLabels = (1..Board.SIZE).map { stringResource(R.string.a11y_board_row, it) }
    val labels = BoardDescription.Labels(
        score = { scoreLabel },
        row = { rowLabels[it - 1] },
        empty = stringResource(R.string.a11y_board_empty),
    )
    BoxWithConstraints {
        BoardView(
            side = maxWidth,
            tiles = ui.tiles,
            hints = ui.hints,
            refused = ui.refused,
            description = BoardDescription.describe(ui.board, ui.score, labels),
            moveLabels = MoveLabels(
                up = stringResource(R.string.a11y_move_up),
                down = stringResource(R.string.a11y_move_down),
                left = stringResource(R.string.a11y_move_left),
                right = stringResource(R.string.a11y_move_right),
            ),
            reducedMotion = reducedMotion,
            onMove = onMove,
        )
    }
}

/** UI-03: the system "Remove animations" setting turns motion off. */
@Composable
private fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

@Composable
private fun Header(ui: GameUiState, reducedMotion: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.wordmark),
            style = GameType.Wordmark,
            color = Tokens.Paper,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        Box {
            ScoreBox(stringResource(R.string.label_score), ui.score)
            if (ui.gained > 0 && !reducedMotion) Gain(ui.gained, ui.moves, Modifier.align(Alignment.CenterEnd))
        }
        ScoreBox(stringResource(R.string.label_best), ui.best)
    }
}

@Composable
private fun ScoreBox(label: String, value: Int) {
    Column(
        Modifier
            .border(Tokens.Outline, Tokens.Line, Tokens.ButtonShape)
            .widthIn(min = 72.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .semantics(mergeDescendants = true) { contentDescription = "$label $value" },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, style = GameType.Label, color = Tokens.Soft)
        Text(value.toString(), style = GameType.Score, color = Tokens.Paper, maxLines = 1)
    }
}

/** The points of the last move, rising from the score. */
@Composable
private fun Gain(points: Int, move: Int, modifier: Modifier) {
    val rise = remember(move) { Animatable(0f) }
    LaunchedEffect(move) { rise.animateTo(1f, tween(Tokens.GAIN_MS)) }
    Text(
        text = stringResource(R.string.points_won, points),
        style = GameType.Button,
        color = Tokens.Sun,
        modifier = modifier.padding(end = 12.dp).clearAndSetSemantics { }.graphicsLayer {
            alpha = 1f - rise.value
            translationY = -28.dp.toPx() * rise.value
        },
    )
}

@Composable
private fun Controls(
    canUndo: Boolean,
    sound: Boolean,
    onUndo: () -> Unit,
    onNewGame: () -> Unit,
    onSound: () -> Unit,
    onHelp: () -> Unit,
) {
    val soundState = stringResource(if (sound) R.string.sound_on else R.string.sound_off)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IconButton(LineIcon.UNDO, stringResource(R.string.action_undo), onUndo, Modifier.weight(1f), enabled = canUndo)
        IconButton(LineIcon.NEW, stringResource(R.string.action_new_game), onNewGame, Modifier.weight(1f))
        IconButton(
            if (sound) LineIcon.SOUND_ON else LineIcon.SOUND_OFF,
            stringResource(R.string.action_sound),
            onSound,
            Modifier.weight(1f).semantics { stateDescription = soundState },
        )
        IconButton(LineIcon.HELP, stringResource(R.string.action_help), onHelp, Modifier.weight(1f))
    }
}

/** A11Y-03: every control has a label and at least a 48 dp touch target. */
@Composable
private fun IconButton(icon: LineIcon, label: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean = true) {
    val color = if (enabled) Tokens.Paper else Tokens.Faint
    Column(
        modifier
            .heightIn(min = Tokens.ButtonHeight)
            .clip(Tokens.ButtonShape)
            .border(Tokens.Outline, Tokens.Line, Tokens.ButtonShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LineIconView(icon, color)
        Text(label, style = GameType.Button, color = color, textAlign = TextAlign.Center, maxLines = 2)
    }
}
