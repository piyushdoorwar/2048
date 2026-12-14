package com.piyushdoorwar.twofold.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.piyushdoorwar.twofold.R
import com.piyushdoorwar.twofold.ui.theme.Tokens
import com.piyushdoorwar.twofold.ui.theme.TwofoldType

/** GM-07, GM-08, GM-10 and UI-07. Back dismisses each dialog (IN-03). */
@Composable
fun GameDialogs(
    dialog: GameDialog?,
    score: Int,
    onKeepPlaying: () -> Unit,
    onNewGame: () -> Unit,
    onClose: () -> Unit,
) {
    when (dialog) {
        null -> Unit
        GameDialog.WIN -> TwofoldDialog(
            title = stringResource(R.string.win_title),
            text = stringResource(R.string.win_text),
            confirm = stringResource(R.string.win_keep_playing) to onKeepPlaying,
            dismiss = stringResource(R.string.action_new_game) to onNewGame,
            onDismissRequest = onKeepPlaying,
        )
        GameDialog.GAME_OVER -> TwofoldDialog(
            title = stringResource(R.string.over_title),
            text = stringResource(R.string.over_text, score),
            confirm = stringResource(R.string.over_try_again) to onNewGame,
            dismiss = stringResource(R.string.over_close) to onClose,
            onDismissRequest = onClose,
        )
        GameDialog.CONFIRM_NEW_GAME -> TwofoldDialog(
            title = stringResource(R.string.confirm_title),
            text = stringResource(R.string.confirm_text),
            confirm = stringResource(R.string.action_new_game) to onNewGame,
            dismiss = stringResource(R.string.confirm_cancel) to onClose,
            onDismissRequest = onClose,
        )
        GameDialog.HOW_TO_PLAY -> TwofoldDialog(
            title = stringResource(R.string.help_title),
            text = stringResource(R.string.help_rules),
            confirm = stringResource(R.string.help_done) to onClose,
            dismiss = null,
            onDismissRequest = onClose,
        )
    }
}

@Composable
private fun TwofoldDialog(
    title: String,
    text: String,
    confirm: Pair<String, () -> Unit>,
    dismiss: Pair<String, () -> Unit>?,
    onDismissRequest: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = Tokens.Panel,
        titleContentColor = Tokens.Text,
        textContentColor = Tokens.TextSecondary,
        shape = Tokens.BoardShape,
        title = { Text(title) },
        text = { Text(text, style = TwofoldType.Body) },
        confirmButton = {
            TextButton(
                onClick = confirm.second,
                colors = ButtonDefaults.textButtonColors(contentColor = Tokens.Accent2),
            ) { Text(confirm.first, style = TwofoldType.Button) }
        },
        dismissButton = if (dismiss == null) {
            null
        } else {
            {
                TextButton(
                    onClick = dismiss.second,
                    colors = ButtonDefaults.textButtonColors(contentColor = Tokens.TextSecondary),
                ) { Text(dismiss.first, style = TwofoldType.Button) }
            }
        },
    )
}
