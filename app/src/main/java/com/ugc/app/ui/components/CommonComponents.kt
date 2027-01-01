package com.ugc.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.ugc.app.ui.theme.StatusColors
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

data class StatusStyle(
    val label: String,
    val color: Color,
    val background: Color,
    val icon: ImageVector
)

fun statusStyle(status: CourseStatus, isDark: Boolean, s: UgcStrings): StatusStyle = when (status) {
    CourseStatus.PASSED_EARLY, CourseStatus.COMPLETED_PASSED -> {
        val c = if (isDark) StatusColors.SuccessDark else StatusColors.SuccessLight
        StatusStyle(
            label = if (status == CourseStatus.PASSED_EARLY) s.statusPassedEarly else s.statusCompletedPassed,
            color = c,
            background = c.copy(alpha = if (isDark) 0.18f else 0.12f),
            icon = Icons.Rounded.CheckCircle
        )
    }
    CourseStatus.ON_TRACK -> {
        val c = if (isDark) StatusColors.InfoDark else StatusColors.InfoLight
        StatusStyle(
            label = s.statusOnTrack,
            color = c,
            background = c.copy(alpha = if (isDark) 0.18f else 0.12f),
            icon = Icons.AutoMirrored.Rounded.TrendingUp
        )
    }
    CourseStatus.NEEDS_HIGH_SCORE, CourseStatus.INCOMPLETE_BREAKDOWN -> {
        val c = if (isDark) StatusColors.WarningDark else StatusColors.WarningLight
        StatusStyle(
            label = if (status == CourseStatus.NEEDS_HIGH_SCORE) s.statusNeedsHighScore else s.statusIncompleteBreakdown,
            color = c,
            background = c.copy(alpha = if (isDark) 0.18f else 0.12f),
            icon = Icons.Rounded.WarningAmber
        )
    }
    CourseStatus.NEEDS_BONUS -> {
        val c = if (isDark) StatusColors.BonusDark else StatusColors.BonusLight
        StatusStyle(
            label = s.statusNeedsBonus,
            color = c,
            background = c.copy(alpha = if (isDark) 0.18f else 0.12f),
            icon = Icons.Rounded.Star
        )
    }
    CourseStatus.CANNOT_PASS, CourseStatus.COMPLETED_FAILED -> {
        val c = if (isDark) StatusColors.DangerDark else StatusColors.DangerLight
        StatusStyle(
            label = if (status == CourseStatus.CANNOT_PASS) s.statusCannotPass else s.statusCompletedFailed,
            color = c,
            background = c.copy(alpha = if (isDark) 0.18f else 0.12f),
            icon = Icons.Rounded.ErrorOutline
        )
    }
    CourseStatus.NO_GRADES -> {
        val c = if (isDark) StatusColors.NeutralDark else StatusColors.NeutralLight
        StatusStyle(
            label = s.statusNoGrades,
            color = c,
            background = c.copy(alpha = if (isDark) 0.18f else 0.12f),
            icon = Icons.Rounded.HourglassEmpty
        )
    }
}

@Composable
fun StatusBadge(
    style: StatusStyle,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(style.background)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = style.icon,
            contentDescription = null,
            tint = style.color,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = style.label,
            style = MaterialTheme.typography.labelMedium,
            color = style.color,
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
    fillColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val thresholdColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
    val projectedColor = fillColor.copy(alpha = 0.28f)

    val animatedEarned by animateFloatAsState(
        targetValue = (earnedPercent / 100.0).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "earnedBar"
    )
    val animatedProjected by animateFloatAsState(
        targetValue = ((projectedPercent ?: 0.0) / 100.0).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "projectedBar"
    )
    val passRatio = (passingThreshold / 100.0).toFloat().coerceIn(0f, 1f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height + 6.dp)
    ) {
        val barHeight = height.toPx()
        val topY = (size.height - barHeight) / 2f
        val radius = CornerRadius(barHeight / 2f, barHeight / 2f)

        // Track
        drawRoundRect(
            color = trackColor,
            topLeft = Offset(0f, topY),
            size = Size(size.width, barHeight),
            cornerRadius = radius
        )

        // Projected ghost bar
        if (animatedProjected > animatedEarned) {
            drawRoundRect(
                color = projectedColor,
                topLeft = Offset(0f, topY),
                size = Size(size.width * animatedProjected, barHeight),
                cornerRadius = radius
            )
        }

        // Earned solid bar
        if (animatedEarned > 0f) {
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(0f, topY),
                size = Size((size.width * animatedEarned).coerceAtLeast(barHeight * 0.6f), barHeight),
                cornerRadius = radius
            )
        }

        // Passing threshold tick mark (always LTR mathematical scale 0..100%)
        val tickX = (size.width * passRatio).coerceIn(2f, size.width - 2f)
        drawLine(
            color = thresholdColor,
            start = Offset(tickX, 0f),
            end = Offset(tickX, size.height),
            strokeWidth = 2.5.dp.toPx()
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
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(50))
                .clickable(onClick = onToggleLanguage),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        ) {
            Text(
                text = s.langToggleLabel,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        IconButton(onClick = onToggleTheme) {
            Icon(
                imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = s.themeSetting,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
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
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(text = message, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text(s.delete, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel)
            }
        }
    )
}

@Composable
fun MiniMetricTile(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ColorSwatchRow(
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CourseAccentColors.forEachIndexed { idx, color ->
            val selected = idx == selectedIndex
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(color)
                    .then(
                        if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                        else Modifier
                    )
                    .clickable { onSelect(idx) }
            )
        }
    }
}

@Composable
fun BrandMarkBadge() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "U",
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp
            )
        }
        Column {
            Text(
                text = LocalStrings.current.appName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = LocalStrings.current.appSubtitle,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
