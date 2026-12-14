package com.piyushdoorwar.twofold.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val colors = darkColorScheme(
    primary = Tokens.Accent,
    onPrimary = Tokens.Text,
    secondary = Tokens.Accent2,
    onSecondary = Tokens.Background,
    background = Tokens.Background,
    onBackground = Tokens.Text,
    surface = Tokens.Panel,
    onSurface = Tokens.Text,
    surfaceVariant = Tokens.Panel2,
    onSurfaceVariant = Tokens.TextSecondary,
    surfaceContainer = Tokens.Panel,
    surfaceContainerHigh = Tokens.Panel2,
    outline = Tokens.Border,
)

/** DESIGN.md type: wordmark 40 sp, scores 22 sp, labels 11 sp with wide spacing. */
object TwofoldType {
    val Wordmark = TextStyle(fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp)
    val Score = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold)
    val Label = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
    val Button = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    val Body = TextStyle(fontSize = 14.sp)
}

@Composable
fun TwofoldTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = Typography(), content = content)
}
