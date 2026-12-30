package com.saku.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.saku.app.R

val SfProDisplay = FontFamily(
    Font(R.font.sf_pro_display_regular, FontWeight.Normal),
    Font(R.font.sf_pro_display_medium, FontWeight.Medium),
    Font(R.font.sf_pro_display_semibold, FontWeight.SemiBold),
    Font(R.font.sf_pro_display_bold, FontWeight.Bold)
)

private val base = Typography()

/** Light-weight SF Pro Display hierarchy: medium for emphasis, semibold only for page titles. */
val SakuTypography = Typography(
    displayLarge = base.displayLarge.copy(
        fontFamily = SfProDisplay, fontWeight = FontWeight.Medium,
        fontSize = 40.sp, lineHeight = 46.sp, letterSpacing = (-0.8).sp
    ),
    displayMedium = base.displayMedium.copy(
        fontFamily = SfProDisplay, fontWeight = FontWeight.Medium,
        fontSize = 34.sp, lineHeight = 40.sp, letterSpacing = (-0.6).sp
    ),
    displaySmall = base.displaySmall.copy(
        fontFamily = SfProDisplay, fontWeight = FontWeight.Medium,
        fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.4).sp
    ),
    headlineLarge = base.headlineLarge.copy(
        fontFamily = SfProDisplay, fontWeight = FontWeight.Medium,
        fontSize = 27.sp, lineHeight = 33.sp, letterSpacing = (-0.4).sp
    ),
    headlineMedium = base.headlineMedium.copy(
        fontFamily = SfProDisplay, fontWeight = FontWeight.Medium,
        fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.3).sp
    ),
    headlineSmall = base.headlineSmall.copy(
        fontFamily = SfProDisplay, fontWeight = FontWeight.Medium,
        fontSize = 19.sp, lineHeight = 25.sp, letterSpacing = (-0.2).sp
    ),
    titleLarge = base.titleLarge.copy(
        fontFamily = SfProDisplay, fontWeight = FontWeight.Medium,
        fontSize = 18.sp, lineHeight = 24.sp, letterSpacing = (-0.2).sp
    ),
    titleMedium = base.titleMedium.copy(
        fontFamily = SfProDisplay, fontWeight = FontWeight.Medium,
        fontSize = 15.sp, lineHeight = 21.sp, letterSpacing = (-0.1).sp
    ),
    titleSmall = base.titleSmall.copy(
        fontFamily = SfProDisplay, fontWeight = FontWeight.Medium,
        fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.sp
    ),
    bodyLarge = base.bodyLarge.copy(
        fontFamily = SfProDisplay, fontWeight = FontWeight.Normal,
        fontSize = 15.sp, lineHeight = 22.sp, letterSpacing = 0.sp
    ),
    bodyMedium = base.bodyMedium.copy(
        fontFamily = SfProDisplay, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.sp
    ),
    bodySmall = base.bodySmall.copy(
        fontFamily = SfProDisplay, fontWeight = FontWeight.Normal,
        fontSize = 12.sp, lineHeight = 17.sp, letterSpacing = 0.sp
    ),
    labelLarge = base.labelLarge.copy(
        fontFamily = SfProDisplay, fontWeight = FontWeight.Medium,
        fontSize = 14.sp, lineHeight = 19.sp, letterSpacing = 0.sp
    ),
    labelMedium = base.labelMedium.copy(
        fontFamily = SfProDisplay, fontWeight = FontWeight.Medium,
        fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.1.sp
    ),
    labelSmall = base.labelSmall.copy(
        fontFamily = SfProDisplay, fontWeight = FontWeight.Medium,
        fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.2.sp
    )
)

/** Amount styles with tabular figures so numbers do not jump while typing. */
val AmountHeroStyle = TextStyle(
    fontFamily = SfProDisplay,
    fontWeight = FontWeight.Medium,
    fontSize = 32.sp,
    lineHeight = 38.sp,
    letterSpacing = (-0.8).sp,
    fontFeatureSettings = "tnum"
)

val AmountLargeStyle = TextStyle(
    fontFamily = SfProDisplay,
    fontWeight = FontWeight.Medium,
    fontSize = 20.sp,
    lineHeight = 26.sp,
    letterSpacing = (-0.2).sp,
    fontFeatureSettings = "tnum"
)

val AmountMediumStyle = TextStyle(
    fontFamily = SfProDisplay,
    fontWeight = FontWeight.Medium,
    fontSize = 14.sp,
    lineHeight = 19.sp,
    fontFeatureSettings = "tnum"
)

val KeypadNumberStyle = TextStyle(
    fontFamily = SfProDisplay,
    fontWeight = FontWeight.Medium,
    fontSize = 22.sp,
    lineHeight = 26.sp
)
