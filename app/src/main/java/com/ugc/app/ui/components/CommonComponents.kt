package com.ugc.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugc.app.calc.CourseStatus
import com.ugc.app.i18n.LocalStrings
import com.ugc.app.i18n.UgcStrings
import com.ugc.app.ui.theme.CourseAccentColors
import java.util.Locale
import kotlin.math.abs

fun fmt(value: Double, decimals: Int = 1, trimZero: Boolean = true): String {
    val clean = if (abs(value) < 1e-9) 0.0 else value
    val formatted = String.format(Locale.US, "%.${decimals}f", clean)
    return if (trimZero && formatted.contains('.')) {
        formatted.trimEnd('0').trimEnd('.')
    } else {
        formatted
    }
}

fun parseLocalizedDouble(text: String): Double? {
    val normalized = text
        .trim()
        .replace('٠', '0')
        .replace('١', '1')
        .replace('٢', '2')
        .replace('٣', '3')
        .replace('٤', '4')
        .replace('٥', '5')
        .replace('٦', '6')
        .replace('٧', '7')
        .replace('٨', '8')
        .replace('٩', '9')
        .replace('٫', '.')
        .replace(',', '.')
    return normalized.toDoubleOrNull()
}

fun courseAccentColor(index: Int): Color {
    val idx = ((index % CourseAccentColors.size) + CourseAccentColors.size) % CourseAccentColors.size
    return CourseAccentColors[idx]
}

@Composable
fun isAppDarkTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

@Composable
fun cardHairlineBorder(): BorderStroke = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)

@Composable
fun monoChipColors(): SelectableChipColors = FilterChipDefaults.filterChipColors(
    containerColor = Color.Transparent,
    labelColor = MaterialTheme.colorScheme.onSurface,
    selectedContainerColor = MaterialTheme.colorScheme.primary,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
)

@Composable
fun monoChipBorder(selected: Boolean): BorderStroke = BorderStroke(
    width = 1.dp,
    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
)

data class StatusStyle(
    val label: String,
    val color: Color,
    val contentColor: Color,
    val background: Color,
    val borderColor: Color?,
    val borderWidth: Dp = 1.dp,
    val icon: ImageVector
)

fun statusStyle(status: CourseStatus, isDark: Boolean, s: UgcStrings): StatusStyle {
    val fg = if (isDark) Color.White else Color(0xFF0A0A0A)
    val inv = if (isDark) Color.Black else Color.White
    val softBg = if (isDark) Color(0xFF1E1E1E) else Color(0xFFF2F2F2)
    val subtleBorder = if (isDark) Color(0xFF3A3A3A) else Color(0xFFD4D4D4)
    val muted = if (isDark) Color(0xFFA3A3A3) else Color(0xFF666666)

    return when (status) {
        CourseStatus.PASSED_EARLY, CourseStatus.COMPLETED_PASSED -> StatusStyle(
            label = if (status == CourseStatus.PASSED_EARLY) s.statusPassedEarly else s.statusCompletedPassed,
            color = fg,
            contentColor = inv,
            background = fg,
            borderColor = null,
            icon = Icons.Rounded.CheckCircle
        )
        CourseStatus.ON_TRACK -> StatusStyle(
            label = s.statusOnTrack,
            color = fg,
            contentColor = fg,
            background = softBg,
            borderColor = subtleBorder,
            icon = Icons.AutoMirrored.Rounded.TrendingUp
        )
        CourseStatus.NEEDS_HIGH_SCORE, CourseStatus.INCOMPLETE_BREAKDOWN -> StatusStyle(
            label = if (status == CourseStatus.NEEDS_HIGH_SCORE) s.statusNeedsHighScore else s.statusIncompleteBreakdown,
            color = fg,
            contentColor = fg,
            background = Color.Transparent,
            borderColor = fg.copy(alpha = 0.65f),
            borderWidth = 1.dp,
            icon = Icons.Rounded.WarningAmber
        )
        CourseStatus.NEEDS_BONUS -> StatusStyle(
            label = s.statusNeedsBonus,
            color = fg,
            contentColor = fg,
            background = softBg,
            borderColor = fg.copy(alpha = 0.45f),
            borderWidth = 1.dp,
            icon = Icons.Rounded.Star
        )
        CourseStatus.CANNOT_PASS, CourseStatus.COMPLETED_FAILED -> StatusStyle(
            label = if (status == CourseStatus.CANNOT_PASS) s.statusCannotPass else s.statusCompletedFailed,
            color = fg,
            contentColor = fg,
            background = Color.Transparent,
            borderColor = fg,
            borderWidth = 1.5.dp,
            icon = Icons.Rounded.ErrorOutline
        )
        CourseStatus.NO_GRADES -> StatusStyle(
            label = s.statusNoGrades,
            color = muted,
            contentColor = muted,
            background = softBg,
            borderColor = subtleBorder,
            icon = Icons.Rounded.HourglassEmpty
        )
    }
}

@Composable
fun StatusBadge(
    style: StatusStyle,
    modifier: Modifier = Modifier
) {
    val borderMod = if (style.borderColor != null) {
        Modifier.border(style.borderWidth, style.borderColor, RoundedCornerShape(50))
    } else {
        Modifier
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(style.background)
            .then(borderMod)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = style.icon,
            contentDescription = null,
            tint = style.contentColor,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = style.label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
            color = style.contentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PassThresholdProgressBar(
    earnedPercent: Double,
    projectedPercent: Double?,
    passingThreshold: Double,
    modifier: Modifier = Modifier,
    height: Dp = 7.dp
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val earnedColor = MaterialTheme.colorScheme.primary
    val projectedColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
    val thresholdColor = MaterialTheme.colorScheme.onSurface

    val animatedEarned by animateFloatAsState(
        targetValue = (earnedPercent / 100.0).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 400),
        label = "earnedBar"
    )
    val animatedProjected by animateFloatAsState(
        targetValue = ((projectedPercent ?: 0.0) / 100.0).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 400),
        label = "projectedBar"
    )
    val passRatio = (passingThreshold / 100.0).toFloat().coerceIn(0f, 1f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height + 8.dp)
    ) {
        val barHeight = height.toPx()
        val topY = (size.height - barHeight) / 2f
        val radius = CornerRadius(barHeight / 2f, barHeight / 2f)

        drawRoundRect(
            color = trackColor,
            topLeft = Offset(0f, topY),
            size = Size(size.width, barHeight),
            cornerRadius = radius
        )

        if (animatedProjected > animatedEarned) {
            drawRoundRect(
                color = projectedColor,
                topLeft = Offset(0f, topY),
                size = Size(size.width * animatedProjected, barHeight),
                cornerRadius = radius
            )
        }

        if (animatedEarned > 0f) {
            drawRoundRect(
                color = earnedColor,
                topLeft = Offset(0f, topY),
                size = Size((size.width * animatedEarned).coerceAtLeast(barHeight), barHeight),
                cornerRadius = radius
            )
        }

        val tickX = (size.width * passRatio).coerceIn(2f, size.width - 2f)
        drawLine(
            color = thresholdColor,
            start = Offset(tickX, 0f),
            end = Offset(tickX, size.height),
            strokeWidth = 2.dp.toPx()
        )
    }
}

@Composable
fun TopBarQuickActions(
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val s = LocalStrings.current
    val isDark = isAppDarkTheme()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(50))
                .clickable(onClick = onToggleLanguage),
            color = MaterialTheme.colorScheme.surface
        ) {
            Text(
                text = s.langToggleLabel,
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        IconButton(onClick = onToggleTheme) {
            Icon(
                imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = s.themeSetting,
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(text = message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
            ) {
                Text(s.delete, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
            ) {
                Text(s.cancel)
            }
        }
    )
}

@Composable
fun MiniMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 8.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.5.sp),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.5.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun BrandMarkBadge() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "U",
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )
        }
        Column {
            Text(
                text = LocalStrings.current.appName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                letterSpacing = 0.5.sp
            )
            Text(
                text = LocalStrings.current.appSubtitle,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
