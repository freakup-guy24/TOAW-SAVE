package com.toaw.save.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.toaw.save.data.NotebookTheme
import com.toaw.save.data.PaperPattern
import com.toaw.save.data.SurfaceStyle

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
    val orbPrimary: Color,
    val orbSecondary: Color,
    val glassBorder: Color,
    val isDark: Boolean,
    val defaultGlass: Boolean = false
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
    orbPrimary = Color(0xFFFFB59D),
    orbSecondary = Color(0xFFA7C7E7),
    glassBorder = Color(0x99FFFFFF),
    isDark = false
)

val AcrylicGlassPalette = NotebookPalette(
    paperBg = Color(0xFFEEF3FA),
    cardSurface = Color(0xCCFFFFFF),
    cardTint = Color(0x99E7EFF9),
    ink = Color(0xFF141B29),
    mutedInk = Color(0xFF4F5D75),
    shadow = Color(0x331B2B4B),
    accentRed = Color(0xFFE63946),
    accentBlue = Color(0xFF2563EB),
    highlightYellow = Color(0xFFFDE68A),
    ruledLine = Color(0x335B749F),
    marginLine = Color(0x55E63946),
    deletedSurface = Color(0xCCFDECEC),
    orbPrimary = Color(0xFF7DD3FC),
    orbSecondary = Color(0xFFC4B5FD),
    glassBorder = Color(0xEEFFFFFF),
    isDark = false,
    defaultGlass = true
)

val FrostedDarkPalette = NotebookPalette(
    paperBg = Color(0xFF0D111A),
    cardSurface = Color(0xB81A2233),
    cardTint = Color(0x99222C42),
    ink = Color(0xFFF1F5F9),
    mutedInk = Color(0xFF94A3B8),
    shadow = Color(0x66000000),
    accentRed = Color(0xFFFF6B81),
    accentBlue = Color(0xFF60A5FA),
    highlightYellow = Color(0xFF4C3E14),
    ruledLine = Color(0x2894A3B8),
    marginLine = Color(0x44FF6B81),
    deletedSurface = Color(0xB8321922),
    orbPrimary = Color(0xFF1D4ED8),
    orbSecondary = Color(0xFF9333EA),
    glassBorder = Color(0x55FFFFFF),
    isDark = true,
    defaultGlass = true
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
    orbPrimary = Color(0xFF7F1D1D),
    orbSecondary = Color(0xFF1E3A5F),
    glassBorder = Color(0x44FFFFFF),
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
    orbPrimary = Color(0xFF88C0D0),
    orbSecondary = Color(0xFFB48EAD),
    glassBorder = Color(0xCCFFFFFF),
    isDark = false
)

val BlueprintPalette = NotebookPalette(
    paperBg = Color(0xFF0F2942),
    cardSurface = Color(0xFF143554),
    cardTint = Color(0xFF1B4369),
    ink = Color(0xFFEBF6FF),
    mutedInk = Color(0xFF9AC5E8),
    shadow = Color(0xFF071726),
    accentRed = Color(0xFFFF7A66),
    accentBlue = Color(0xFF5ED3F3),
    highlightYellow = Color(0xFF4E4B18),
    ruledLine = Color(0x337EC8F5),
    marginLine = Color(0x775ED3F3),
    deletedSurface = Color(0xFF3A232D),
    orbPrimary = Color(0xFF0284C7),
    orbSecondary = Color(0xFF38BDF8),
    glassBorder = Color(0x667EC8F5),
    isDark = true
)

val MintJournalPalette = NotebookPalette(
    paperBg = Color(0xFFEEF7F1),
    cardSurface = Color(0xFFFAFDFB),
    cardTint = Color(0xFFE2F0E7),
    ink = Color(0xFF162A20),
    mutedInk = Color(0xFF4D6B5A),
    shadow = Color(0xFF162A20),
    accentRed = Color(0xFFD9534F),
    accentBlue = Color(0xFF217A5B),
    highlightYellow = Color(0xFFF6E58D),
    ruledLine = Color(0xFFD1E6D8),
    marginLine = Color(0xFF217A5B),
    deletedSurface = Color(0xFFFDF0EF),
    orbPrimary = Color(0xFF6EE7B7),
    orbSecondary = Color(0xFF93C5FD),
    glassBorder = Color(0xCCFFFFFF),
    isDark = false
)

val CyberNeonPalette = NotebookPalette(
    paperBg = Color(0xFF08090D),
    cardSurface = Color(0xFF11131C),
    cardTint = Color(0xFF191D2B),
    ink = Color(0xFFE6FFFA),
    mutedInk = Color(0xFF81A1B8),
    shadow = Color(0xFF00F5D4),
    accentRed = Color(0xFFFF2A85),
    accentBlue = Color(0xFF00BBF9),
    highlightYellow = Color(0xFF3F3D0B),
    ruledLine = Color(0x2200F5D4),
    marginLine = Color(0x66FF2A85),
    deletedSurface = Color(0xFF29111E),
    orbPrimary = Color(0xFFFF2A85),
    orbSecondary = Color(0xFF00F5D4),
    glassBorder = Color(0x8800F5D4),
    isDark = true
)

data class UiRenderStyle(
    val surfaceStyle: SurfaceStyle = SurfaceStyle.NOTEBOOK_INK,
    val paperPattern: PaperPattern = PaperPattern.RULED,
    val enableBlur: Boolean = true
)

val LocalNotebookPalette = staticCompositionLocalOf { NotebookDayPalette }
val LocalUiRenderStyle = staticCompositionLocalOf { UiRenderStyle() }

fun paletteFor(theme: NotebookTheme): NotebookPalette = when (theme) {
    NotebookTheme.NOTEBOOK -> NotebookDayPalette
    NotebookTheme.ACRYLIC_GLASS -> AcrylicGlassPalette
    NotebookTheme.FROSTED_DARK -> FrostedDarkPalette
    NotebookTheme.INK_NIGHT -> InkNightPalette
    NotebookTheme.NORD_PAPER -> NordPaperPalette
    NotebookTheme.BLUEPRINT -> BlueprintPalette
    NotebookTheme.MINT_JOURNAL -> MintJournalPalette
    NotebookTheme.CYBER_NEON -> CyberNeonPalette
}

@Composable
fun ToawNotebookTheme(
    theme: NotebookTheme,
    surfaceStyle: SurfaceStyle,
    paperPattern: PaperPattern,
    enableBlur: Boolean,
    content: @Composable () -> Unit
) {
    val palette = paletteFor(theme)
    val style = UiRenderStyle(
        surfaceStyle = surfaceStyle,
        paperPattern = paperPattern,
        enableBlur = enableBlur
    )
    CompositionLocalProvider(
        LocalNotebookPalette provides palette,
        LocalUiRenderStyle provides style
    ) {
        content()
    }
}
