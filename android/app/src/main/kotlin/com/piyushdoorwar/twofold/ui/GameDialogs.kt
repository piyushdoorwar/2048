package com.piyushdoorwar.twofold.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.piyushdoorwar.twofold.R
import com.piyushdoorwar.twofold.ui.theme.GameType
import com.piyushdoorwar.twofold.ui.theme.Tokens

/** GM-07, GM-08, GM-10 and UI-07. Back does the harmless thing in each (IN-03). */
@Composable
fun GameDialogs(
    dialog: GameDialog?,
    reducedMotion: Boolean,
    onKeepGoing: () -> Unit,
    onNewGame: () -> Unit,
    onClose: () -> Unit,
) {
    val newGame = stringResource(R.string.action_new_game)
    when (dialog) {
        null -> Unit
        GameDialog.WIN -> Paper(stringResource(R.string.win_title), onKeepGoing, centred = true) {
            HappySun(reducedMotion)
            MainChoice(stringResource(R.string.win_keep_going), onKeepGoing)
            Choice(newGame, onNewGame)
        }
        GameDialog.GAME_OVER -> Paper(stringResource(R.string.over_title), onClose, centred = true) {
            FallenSun(reducedMotion)
            Text(stringResource(R.string.over_text), style = GameType.Body, color = Tokens.Ink)
            MainChoice(newGame, onNewGame)
            Choice(stringResource(R.string.over_look), onClose)
        }
        GameDialog.CONFIRM_NEW_GAME -> Paper(stringResource(R.string.confirm_title), onClose, centred = true) {
            Text(stringResource(R.string.confirm_text), style = GameType.Body, color = Tokens.Ink)
            MainChoice(newGame, onNewGame)
            Choice(stringResource(R.string.confirm_keep), onClose)
        }
        GameDialog.HOW_TO_PLAY -> Paper(stringResource(R.string.help_title), onClose) {
            Row(
                Modifier.fillMaxWidth().clearAndSetSemantics { },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TileFace(8, boardSize = EXAMPLE * 4, Modifier.size(EXAMPLE).clip(Tokens.ButtonShape))
                Text("+", style = GameType.Title, color = Tokens.Ink)
                TileFace(8, boardSize = EXAMPLE * 4, Modifier.size(EXAMPLE).clip(Tokens.ButtonShape))
                Text("=", style = GameType.Title, color = Tokens.Ink)
                TileFace(16, boardSize = EXAMPLE * 4, Modifier.size(EXAMPLE).clip(Tokens.ButtonShape))
            }
            Text(stringResource(R.string.help_slide), style = GameType.Body, color = Tokens.Ink)
            Text(stringResource(R.string.help_goal), style = GameType.Body, color = Tokens.Ink)
            MainChoice(stringResource(R.string.help_done), onClose)
            Text(stringResource(R.string.help_credit), style = GameType.Small, color = Tokens.Ink)
        }
    }
}

private val EXAMPLE = 64.dp

@Composable
private fun Paper(title: String, onDismiss: () -> Unit, centred: Boolean = false, content: @Composable () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .clip(Tokens.DialogShape)
                .background(Tokens.Paper)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = if (centred) Alignment.CenterHorizontally else Alignment.Start,
        ) {
            Text(title, style = GameType.Title, color = Tokens.Ink, modifier = Modifier.semantics { heading() })
            content()
        }
    }
}

@Composable
private fun MainChoice(label: String, onClick: () -> Unit) = Box(
    Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(Tokens.ButtonShape).background(Tokens.Ink)
        .clickable(role = Role.Button, onClick = onClick),
    contentAlignment = Alignment.Center,
) { Text(label, style = GameType.Choice, color = Tokens.Paper) }

@Composable
private fun Choice(label: String, onClick: () -> Unit) = Box(
    Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(Tokens.ButtonShape).clickable(role = Role.Button, onClick = onClick),
    contentAlignment = Alignment.Center,
) { Text(label, style = GameType.Choice, color = Tokens.Ink) }
