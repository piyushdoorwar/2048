package com.piyushdoorwar.twofold.ui

import android.os.Build
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piyushdoorwar.twofold.R
import com.piyushdoorwar.twofold.game.Board
import com.piyushdoorwar.twofold.game.BoardDescription
import com.piyushdoorwar.twofold.game.Direction
import com.piyushdoorwar.twofold.ui.theme.Tokens
import com.piyushdoorwar.twofold.ui.theme.TwofoldType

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
            .background(Tokens.Background)
            // IN-02: arrow keys and W, A, S, D.
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                val direction = when (event.key) {
                    Key.DirectionUp, Key.W -> Direction.UP
                    Key.DirectionDown, Key.S -> Direction.DOWN
                    Key.DirectionLeft, Key.A -> Direction.LEFT
                    Key.DirectionRight, Key.D -> Direction.RIGHT
                    else -> null
                }
                direction?.let(viewModel::move)
                direction != null
            }
            .focusRequester(focus)
            .focusable(),
    ) {
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .safeDrawingPadding()
                .widthIn(max = Tokens.MaxWidth)
                .fillMaxWidth()
                .padding(Tokens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Header(score = ui.score, best = ui.best, reducedMotion = reducedMotion)
            Toolbar(
                canUndo = ui.canUndo,
                volume = ui.volume,
                onNewGame = viewModel::requestNewGame,
                onUndo = viewModel::undo,
                onRules = viewModel::showHowToPlay,
                onVolume = viewModel::setVolume,
            )
            StatusLine(ui.toast)
            val scoreLabel = stringResource(R.string.a11y_board_score, ui.score)
            val rowLabels = (1..Board.SIZE).map { stringResource(R.string.a11y_board_row, it) }
            val labels = BoardDescription.Labels(
                score = { scoreLabel },
                row = { rowLabels[it - 1] },
                empty = stringResource(R.string.a11y_board_empty),
            )
            BoardView(
                tiles = ui.tiles,
                hints = ui.hints,
                description = BoardDescription.describe(ui.board, ui.score, labels),
                moveLabels = MoveLabels(
                    up = stringResource(R.string.a11y_move_up),
                    down = stringResource(R.string.a11y_move_down),
                    left = stringResource(R.string.a11y_move_left),
                    right = stringResource(R.string.a11y_move_right),
                ),
                reducedMotion = reducedMotion,
                onMove = viewModel::move,
            )
        }
        GameDialogs(
            dialog = ui.dialog,
            score = ui.score,
            onKeepPlaying = viewModel::keepPlaying,
            onNewGame = viewModel::startNewGame,
            onClose = viewModel::closeDialog,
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
private fun Header(score: Int, best: Int, reducedMotion: Boolean) {
    val shownScore by animateIntAsState(
        targetValue = score,
        animationSpec = if (reducedMotion) snap() else tween(Tokens.SCORE_MS),
        label = "score",
    )
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.wordmark),
            style = TwofoldType.Wordmark,
            color = Tokens.Text,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        ScoreBox(stringResource(R.string.label_score), shownScore, score)
        ScoreBox(stringResource(R.string.label_best), best, best)
    }
}

@Composable
private fun ScoreBox(label: String, shown: Int, actual: Int) {
    Column(
        Modifier
            .clip(Tokens.PillShape)
            .background(Tokens.Panel)
            .widthIn(min = 72.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .semantics(mergeDescendants = true) { contentDescription = "$label $actual" },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label.uppercase(), style = TwofoldType.Label, color = Tokens.TextSecondary)
        Text(shown.toString(), style = TwofoldType.Score, color = Tokens.Text, maxLines = 1)
    }
}

@Composable
private fun Toolbar(
    canUndo: Boolean,
    volume: Int,
    onNewGame: () -> Unit,
    onUndo: () -> Unit,
    onRules: () -> Unit,
    onVolume: (Int) -> Unit,
) {
    var soundOpen by rememberSaveable { mutableStateOf(false) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        PillButton(stringResource(R.string.action_new_game), onNewGame, Modifier.weight(1f))
        PillButton(stringResource(R.string.action_undo), onUndo, Modifier.weight(1f), enabled = canUndo)
        Box(Modifier.weight(1f)) {
            PillButton(stringResource(R.string.action_sound), { soundOpen = true }, Modifier.fillMaxWidth())
            // AU-02 / IN-03: back closes the popup first.
            DropdownMenu(
                expanded = soundOpen,
                onDismissRequest = { soundOpen = false },
                containerColor = Tokens.Panel2,
            ) {
                Column(Modifier.width(240.dp).padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(stringResource(R.string.sound_volume, volume), style = TwofoldType.Body, color = Tokens.Text)
                    val sliderLabel = stringResource(R.string.sound_slider)
                    Slider(
                        value = volume.toFloat(),
                        onValueChange = { onVolume(it.toInt()) },
                        valueRange = 0f..100f,
                        steps = 19,
                        colors = SliderDefaults.colors(
                            thumbColor = Tokens.Accent,
                            activeTrackColor = Tokens.Accent,
                            inactiveTrackColor = Tokens.Cell,
                            activeTickColor = Tokens.Accent2,
                            inactiveTickColor = Tokens.Muted,
                        ),
                        modifier = Modifier.semantics { contentDescription = sliderLabel },
                    )
                }
            }
        }
        PillButton(stringResource(R.string.action_rules), onRules, Modifier.weight(1f))
    }
}

/** A11Y-03: every control has a label and at least a 48 dp touch target. */
@Composable
private fun PillButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Box(
        modifier
            .heightIn(min = Tokens.MinTouch)
            .clip(Tokens.PillShape)
            .background(if (enabled) Tokens.Panel2 else Tokens.Panel)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = TwofoldType.Button,
            color = if (enabled) Tokens.Text else Tokens.Muted,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

@Composable
private fun StatusLine(toast: Toast?) {
    Text(
        text = toast?.let { stringResource(it.message) }.orEmpty(),
        style = TwofoldType.Body,
        color = Tokens.TextSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 20.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
    )
}
