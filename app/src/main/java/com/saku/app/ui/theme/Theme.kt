package com.saku.app.ui.theme

import android.app.Activity
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalSakuColors = staticCompositionLocalOf { LightSakuColors }

val MaterialTheme.saku: SakuColors
    @Composable
    @ReadOnlyComposable
    get() = LocalSakuColors.current

private val SakuShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SakuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val sakuColors = if (darkTheme) DarkSakuColors else LightSakuColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
            window.statusBarColor = AndroidColor.TRANSPARENT
            window.navigationBarColor = AndroidColor.TRANSPARENT
        }
    }

    CompositionLocalProvider(LocalSakuColors provides sakuColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SakuTypography,
            shapes = SakuShapes,
            content = content
        )
    }
}

/** Safely parse "#RRGGBB" colors saved in the database. */
fun parseHexColor(hex: String, fallback: Color = Color(0xFF8A756E)): Color = try {
    Color(AndroidColor.parseColor(hex))
} catch (_: IllegalArgumentException) {
    fallback
}
