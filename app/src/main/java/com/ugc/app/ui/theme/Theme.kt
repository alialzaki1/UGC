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

// Minimalist Black & White Light Palette
val LightBackground = Color(0xFFFAFAFA)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF2F2F2)
val LightOutline = Color(0xFFE0E0E0)
val LightPrimary = Color(0xFF0A0A0A)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFEAEAEA)
val LightOnPrimaryContainer = Color(0xFF0A0A0A)
val LightSecondary = Color(0xFF3A3A3A)
val LightSecondaryContainer = Color(0xFFEEEEEE)
val LightOnSecondaryContainer = Color(0xFF141414)
val LightMuted = Color(0xFF666666)

// Minimalist Black & White Dark Palette
val DarkBackground = Color(0xFF000000)
val DarkSurface = Color(0xFF0F0F0F)
val DarkSurfaceVariant = Color(0xFF1C1C1C)
val DarkOutline = Color(0xFF2B2B2B)
val DarkPrimary = Color(0xFFFFFFFF)
val DarkOnPrimary = Color(0xFF000000)
val DarkPrimaryContainer = Color(0xFF242424)
val DarkOnPrimaryContainer = Color(0xFFFFFFFF)
val DarkSecondary = Color(0xFFD4D4D4)
val DarkSecondaryContainer = Color(0xFF1F1F1F)
val DarkOnSecondaryContainer = Color(0xFFF5F5F5)
val DarkMuted = Color(0xFFA3A3A3)

// Strictly monochrome status tones (differentiated by contrast, fill, border, and icons)
object StatusColors {
    val SuccessLight = Color(0xFF0A0A0A)
    val SuccessDark = Color(0xFFFFFFFF)
    val InfoLight = Color(0xFF262626)
    val InfoDark = Color(0xFFE5E5E5)
    val WarningLight = Color(0xFF525252)
    val WarningDark = Color(0xFFBDBDBD)
    val DangerLight = Color(0xFF171717)
    val DangerDark = Color(0xFFF5F5F5)
    val NeutralLight = Color(0xFF737373)
    val NeutralDark = Color(0xFF8C8C8C)
    val BonusLight = Color(0xFF333333)
    val BonusDark = Color(0xFFD9D9D9)
}

// Grayscale shades kept for backward compatibility with stored course colorIndex
val CourseAccentColors = listOf(
    Color(0xFF0A0A0A),
    Color(0xFF262626),
    Color(0xFF404040),
    Color(0xFF525252),
    Color(0xFF171717),
    Color(0xFF333333),
    Color(0xFF474747),
    Color(0xFF595959)
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    background = LightBackground,
    onBackground = LightPrimary,
    surface = LightSurface,
    onSurface = LightPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightMuted,
    outline = LightOutline,
    outlineVariant = Color(0xFFECECEC),
    error = Color(0xFF171717),
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = Color.Black,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    background = DarkBackground,
    onBackground = DarkPrimary,
    surface = DarkSurface,
    onSurface = DarkPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = DarkOutline,
    outlineVariant = Color(0xFF1E1E1E),
    error = Color(0xFFF5F5F5),
    onError = Color.Black
)

private val UgcTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontSize = 22.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = TextStyle(
        fontSize = 15.5.sp,
        lineHeight = 22.sp,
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
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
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
