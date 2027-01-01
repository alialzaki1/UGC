package com.ugc.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ugc.app.model.ThemeMode

// Academic Emerald / Teal brand palette
val BrandPrimaryLight = Color(0xFF0D7A67)
val BrandOnPrimaryLight = Color(0xFFFFFFFF)
val BrandPrimaryContainerLight = Color(0xFFCFF3EA)
val BrandOnPrimaryContainerLight = Color(0xFF00211A)

val BrandSecondaryLight = Color(0xFF3E6373)
val BrandSecondaryContainerLight = Color(0xFFDCEEF6)
val BrandBackgroundLight = Color(0xFFF6F8F7)
val BrandSurfaceLight = Color(0xFFFFFFFF)
val BrandSurfaceVariantLight = Color(0xFFEAF0EE)
val BrandOutlineLight = Color(0xFFC6D2CE)

val BrandPrimaryDark = Color(0xFF56D4BB)
val BrandOnPrimaryDark = Color(0xFF00382E)
val BrandPrimaryContainerDark = Color(0xFF0B5245)
val BrandOnPrimaryContainerDark = Color(0xFFCFF3EA)

val BrandSecondaryDark = Color(0xFF9ACBE0)
val BrandSecondaryContainerDark = Color(0xFF234756)
val BrandBackgroundDark = Color(0xFF0E1413)
val BrandSurfaceDark = Color(0xFF161E1D)
val BrandSurfaceVariantDark = Color(0xFF202B29)
val BrandOutlineDark = Color(0xFF374744)

// Semantic status colors
object StatusColors {
    val SuccessLight = Color(0xFF0E9F6E)
    val SuccessDark = Color(0xFF34D399)
    val InfoLight = Color(0xFF2563EB)
    val InfoDark = Color(0xFF60A5FA)
    val WarningLight = Color(0xFFD97706)
    val WarningDark = Color(0xFFFBBF24)
    val DangerLight = Color(0xFFDC2626)
    val DangerDark = Color(0xFFF87171)
    val NeutralLight = Color(0xFF64748B)
    val NeutralDark = Color(0xFF94A3B8)
    val BonusLight = Color(0xFF7C3AED)
    val BonusDark = Color(0xFFA78BFA)
}

// Curated course accent colors
val CourseAccentColors = listOf(
    Color(0xFF0D7A67), // Emerald Teal
    Color(0xFF2563EB), // Royal Blue
    Color(0xFFD97706), // Warm Amber
    Color(0xFF7C3AED), // Soft Violet
    Color(0xFFDB2777), // Berry Rose
    Color(0xFF0891B2), // Ocean Cyan
    Color(0xFF4F46E5), // Indigo
    Color(0xFF059669)  // Forest Green
)

private val LightColorScheme = lightColorScheme(
    primary = BrandPrimaryLight,
    onPrimary = BrandOnPrimaryLight,
    primaryContainer = BrandPrimaryContainerLight,
    onPrimaryContainer = BrandOnPrimaryContainerLight,
    secondary = BrandSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = BrandSecondaryContainerLight,
    onSecondaryContainer = Color(0xFF102A36),
    background = BrandBackgroundLight,
    onBackground = Color(0xFF131C1A),
    surface = BrandSurfaceLight,
    onSurface = Color(0xFF131C1A),
    surfaceVariant = BrandSurfaceVariantLight,
    onSurfaceVariant = Color(0xFF465552),
    outline = BrandOutlineLight,
    error = StatusColors.DangerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandPrimaryDark,
    onPrimary = BrandOnPrimaryDark,
    primaryContainer = BrandPrimaryContainerDark,
    onPrimaryContainer = BrandOnPrimaryContainerDark,
    secondary = BrandSecondaryDark,
    onSecondary = Color(0xFF0D2835),
    secondaryContainer = BrandSecondaryContainerDark,
    onSecondaryContainer = Color(0xFFD4ECF7),
    background = BrandBackgroundDark,
    onBackground = Color(0xFFE6EFED),
    surface = BrandSurfaceDark,
    onSurface = Color(0xFFE6EFED),
    surfaceVariant = BrandSurfaceVariantDark,
    onSurfaceVariant = Color(0xFFA2B5B1),
    outline = BrandOutlineDark,
    error = StatusColors.DangerDark
)

private val UgcTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Bold
    ),
    headlineMedium = TextStyle(
        fontSize = 22.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold
    ),
    titleLarge = TextStyle(
        fontSize = 19.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    )
)

@Composable
fun UgcTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (isDark) DarkColorScheme else LightColorScheme,
        typography = UgcTypography,
        content = content
    )
}
