package com.toaw.save.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.toaw.save.data.NotebookTheme

data class NotebookPalette(
    val paperBg: Color,
    val cardSurface: Color,
    val cardTint: Color,
    val ink: Color,
    val mutedInk: Color,
    val shadow: Color,
    val accentRed: Color,
    val accentBlue: Color,
    val highlightYellow: Color,
    val ruledLine: Color,
    val marginLine: Color,
    val deletedSurface: Color,
    val isDark: Boolean
)

val NotebookDayPalette = NotebookPalette(
    paperBg = Color(0xFFFAF6EE),
    cardSurface = Color(0xFFFFFDF9),
    cardTint = Color(0xFFF3ECE0),
    ink = Color(0xFF1A1917),
    mutedInk = Color(0xFF6B655B),
    shadow = Color(0xFF1A1917),
    accentRed = Color(0xFFE05A47),
    accentBlue = Color(0xFF2B5B84),
    highlightYellow = Color(0xFFFFE57F),
    ruledLine = Color(0xFFE6DEC8),
    marginLine = Color(0xFFE05A47),
    deletedSurface = Color(0xFFFFF1EE),
    isDark = false
)

val InkNightPalette = NotebookPalette(
    paperBg = Color(0xFF141417),
    cardSurface = Color(0xFF1E1E24),
    cardTint = Color(0xFF26262E),
    ink = Color(0xFFF2EDE4),
    mutedInk = Color(0xFFA6A096),
    shadow = Color(0xFF000000),
    accentRed = Color(0xFFFF6B57),
    accentBlue = Color(0xFF7FB3D5),
    highlightYellow = Color(0xFF5C4B16),
    ruledLine = Color(0xFF272730),
    marginLine = Color(0xFFFF6B57),
    deletedSurface = Color(0xFF2C1B1B),
    isDark = true
)

val NordPaperPalette = NotebookPalette(
    paperBg = Color(0xFFECEFF4),
    cardSurface = Color(0xFFF8FAFC),
    cardTint = Color(0xFFE5E9F0),
    ink = Color(0xFF2E3440),
    mutedInk = Color(0xFF4C566A),
    shadow = Color(0xFF3B4252),
    accentRed = Color(0xFFBF616A),
    accentBlue = Color(0xFF5E81AC),
    highlightYellow = Color(0xFFEBCB8B),
    ruledLine = Color(0xFFD8DEE9),
    marginLine = Color(0xFFBF616A),
    deletedSurface = Color(0xFFFBEEF0),
    isDark = false
)

val LocalNotebookPalette = staticCompositionLocalOf { NotebookDayPalette }

fun paletteFor(theme: NotebookTheme): NotebookPalette = when (theme) {
    NotebookTheme.NOTEBOOK -> NotebookDayPalette
    NotebookTheme.INK_NIGHT -> InkNightPalette
    NotebookTheme.NORD_PAPER -> NordPaperPalette
}

@Composable
fun ToawNotebookTheme(
    theme: NotebookTheme,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalNotebookPalette provides paletteFor(theme)) {
        content()
    }
}
