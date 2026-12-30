package com.piyushdoorwar.twofold.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.piyushdoorwar.twofold.R

private val colors = darkColorScheme(
    primary = Tokens.Paper,
    onPrimary = Tokens.Ink,
    background = Tokens.Floor,
    onBackground = Tokens.Paper,
    surface = Tokens.Paper,
    onSurface = Tokens.Ink,
)

/** One variable font file holds every weight. */
@OptIn(ExperimentalTextApi::class)
private fun anek(weight: Int) =
    Font(R.font.anek_latin, FontWeight(weight), variationSettings = FontVariation.Settings(FontVariation.weight(weight)))

val Anek = FontFamily(anek(500), anek(600), anek(700), anek(800))

/** DESIGN.md type. */
object GameType {
    private val base = TextStyle(
        fontFamily = Anek,
        fontWeight = FontWeight.Medium,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )
    val Wordmark = base.copy(fontSize = 50.sp, lineHeight = 52.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.03).em)
    val Score = base.copy(fontSize = 22.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum")
    val Label = base.copy(fontSize = 13.sp, lineHeight = 16.sp)
    val Button = base.copy(fontSize = 14.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold)
    val Body = base.copy(fontSize = 16.sp, lineHeight = 22.sp)
    val Small = base.copy(fontSize = 14.sp, lineHeight = 20.sp)
    val Title = base.copy(fontSize = 26.sp, lineHeight = 30.sp, fontWeight = FontWeight.ExtraBold)
    val Choice = base.copy(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold)
    val Number = base.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.03).em)
}

@Composable
fun GameTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, content = content)
}
