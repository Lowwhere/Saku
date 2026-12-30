package com.saku.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Palette: warm near-black neutrals + terracotta/salmon accent.
// Hue harmony: warm neutrals (~20 deg), terracotta accent (~14 deg),
// muted sage (income), dusty blue (transfer), amber (warning).
val Terracotta = Color(0xFFA64738)
val Salmon = Color(0xFFF7A79D)
val Brick = Color(0xFF6E3B32)
val WarmPaper = Color(0xFFF8F2EE)
val WarmInk = Color(0xFF19110F)

val LightColors = lightColorScheme(
    primary = Color(0xFFA64738),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFADDD7),
    onPrimaryContainer = Color(0xFF42120C),
    secondary = Color(0xFF7D5A4D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF5E1D9),
    onSecondaryContainer = Color(0xFF3B2018),
    tertiary = Color(0xFF8A5142),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF3E0D9),
    onTertiaryContainer = Color(0xFF3A1A12),
    background = Color(0xFFF8F2EE),
    onBackground = Color(0xFF221714),
    surface = Color(0xFFFFFCFA),
    onSurface = Color(0xFF221714),
    surfaceVariant = Color(0xFFF0E3DD),
    onSurfaceVariant = Color(0xFF6E5A54),
    outline = Color(0xFF9C8680),
    outlineVariant = Color(0xFFE8DBD5),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCF7F4),
    surfaceContainer = Color(0xFFF6EEE9),
    surfaceContainerHigh = Color(0xFFF1E6E0),
    surfaceContainerHighest = Color(0xFFEBDED7),
    inverseSurface = Color(0xFF382B27),
    inverseOnSurface = Color(0xFFFFEDE8),
    inversePrimary = Color(0xFFF7A79D),
    scrim = Color(0xFF000000)
)

val DarkColors = darkColorScheme(
    primary = Color(0xFFF7A79D),
    onPrimary = Color(0xFF3D0B07),
    primaryContainer = Color(0xFF6E3A31),
    onPrimaryContainer = Color(0xFFFFE2DC),
    secondary = Color(0xFFDDB9AC),
    onSecondary = Color(0xFF3E271F),
    secondaryContainer = Color(0xFF4A2E26),
    onSecondaryContainer = Color(0xFFFADDD1),
    tertiary = Color(0xFFE0B3A5),
    onTertiary = Color(0xFF44231B),
    tertiaryContainer = Color(0xFF4E322A),
    onTertiaryContainer = Color(0xFFFFDDD4),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF19110F),
    onBackground = Color(0xFFF3E7E2),
    surface = Color(0xFF231816),
    onSurface = Color(0xFFF3E7E2),
    surfaceVariant = Color(0xFF33231F),
    onSurfaceVariant = Color(0xFFC2AEA7),
    outline = Color(0xFF8A756E),
    outlineVariant = Color(0xFF3B2A25),
    surfaceContainerLowest = Color(0xFF130C0A),
    surfaceContainerLow = Color(0xFF1E1412),
    surfaceContainer = Color(0xFF261A17),
    surfaceContainerHigh = Color(0xFF2F211D),
    surfaceContainerHighest = Color(0xFF3A2924),
    inverseSurface = Color(0xFFF3E7E2),
    inverseOnSurface = Color(0xFF362723),
    inversePrimary = Color(0xFFA84B3C),
    scrim = Color(0xFF000000)
)

/** Extra semantic colors that are not part of the Material color roles. */
@Immutable
data class SakuColors(
    val isDark: Boolean,
    val income: Color,
    val incomeSoft: Color,
    val expense: Color,
    val expenseSoft: Color,
    val transfer: Color,
    val transferSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val brandSurface: Color,
    val onBrand: Color,
    val onBrandMuted: Color,
    val chartGrid: Color,
    val cardBorder: Color
)

// Strict two-tone accent system: terracotta/salmon + warm taupe over warm neutrals.
// Every semantic token stays inside this pair so icons and amounts look consistent.
val LightSakuColors = SakuColors(
    isDark = false,
    income = Color(0xFFA64738),
    incomeSoft = Color(0xFFFADDD7),
    expense = Color(0xFF7D5A4D),
    expenseSoft = Color(0xFFF5E1D9),
    transfer = Color(0xFF7D5A4D),
    transferSoft = Color(0xFFF5E1D9),
    warning = Color(0xFF8A5142),
    warningSoft = Color(0xFFF3E0D9),
    brandSurface = Color(0xFF9C4739),
    onBrand = Color(0xFFFFF7F4),
    onBrandMuted = Color(0xFFF2D6CF),
    chartGrid = Color(0xFFEADDD7),
    cardBorder = Color(0xFFEDE1DB)
)

val DarkSakuColors = SakuColors(
    isDark = true,
    income = Color(0xFFF7A79D),
    incomeSoft = Color(0xFF3B211C),
    expense = Color(0xFFDDB9AC),
    expenseSoft = Color(0xFF4A2E26),
    transfer = Color(0xFFDDB9AC),
    transferSoft = Color(0xFF4A2E26),
    warning = Color(0xFFE0B3A5),
    warningSoft = Color(0xFF4E322A),
    brandSurface = Color(0xFF6E3B32),
    onBrand = Color(0xFFFFF1ED),
    onBrandMuted = Color(0xFFE6C9C1),
    chartGrid = Color(0xFF33231F),
    cardBorder = Color(0xFF2E201C)
)
