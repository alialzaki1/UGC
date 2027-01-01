package com.ugc.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugc.app.calc.GradeCalculator
import com.ugc.app.i18n.LocalStrings
import com.ugc.app.model.AppData
import com.ugc.app.model.GpaCalcMode
import com.ugc.app.model.GpaScaleEntry
import com.ugc.app.ui.components.GpaScaleEditorDialog
import com.ugc.app.ui.components.MiniMetricTile
import com.ugc.app.ui.components.TopBarQuickActions
import com.ugc.app.ui.components.fmt
import com.ugc.app.ui.components.isAppDarkTheme
import com.ugc.app.ui.components.parseLocalizedDouble
import com.ugc.app.ui.theme.StatusColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GpaScreen(
    data: AppData,
    onSetMode: (GpaCalcMode) -> Unit,
    onUpdatePreviousStats: (Double, Double) -> Unit,
    onToggleCourseInGpa: (String, Boolean) -> Unit,
    onUpdateGpaScale: (Double, List<GpaScaleEntry>) -> Unit,
    onResetGpaScale: () -> Unit,
    onCourseClick: (String) -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val s = LocalStrings.current
    val isDark = isAppDarkTheme()
    val settings = data.settings

    val gpaSummary = remember(data.courses, settings) {
        GradeCalculator.calculateGpa(
            courses = data.courses,
            scale = settings.gpaScale,
            maxGpaScale = settings.maxGpaScale,
            mode = settings.gpaCalcMode,
            previousGpa = settings.previousGpa,
            previousCredits = settings.previousCredits
        )
    }

    var prevGpaText by remember { mutableStateOf(if (settings.previousGpa > 0) fmt(settings.previousGpa, 2) else "") }
    var prevCreditsText by remember { mutableStateOf(if (settings.previousCredits > 0) fmt(settings.previousCredits, 1) else "") }
    var showScaleEditor by remember { mutableStateOf(false) }

    LaunchedEffect(settings.previousGpa, settings.previousCredits) {
        if (parseLocalizedDouble(prevGpaText) != settings.previousGpa && settings.previousGpa == 0.0 && prevGpaText.isNotEmpty()) {
            prevGpaText = ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(s.gpaTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
                actions = {
                    TopBarQuickActions(
                        onToggleLanguage = onToggleLanguage,
                        onToggleTheme = onToggleTheme
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero GPA Card
            item {
                val gradient = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary
                    )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(gradient)
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = s.semesterGpa,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = gpaSummary.semesterGpa?.let { fmt(it, 2, false) } ?: "—",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "${fmt(gpaSummary.semesterCredits)} ${s.creditsShort}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = s.cumulativeGpa,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = gpaSummary.cumulativeGpa?.let { fmt(it, 2, false) } ?: "—",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "${fmt(gpaSummary.cumulativeCredits)} ${s.creditsShort}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${s.gpaScaleMaxLabel}: ${fmt(settings.maxGpaScale, 1)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // Mode selector
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = settings.gpaCalcMode == GpaCalcMode.PROJECTED,
                        onClick = { onSetMode(GpaCalcMode.PROJECTED) },
                        label = { Text(s.gpaModeProjected) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = settings.gpaCalcMode == GpaCalcMode.SECURED,
                        onClick = { onSetMode(GpaCalcMode.SECURED) },
                        label = { Text(s.gpaModeSecured) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Previous GPA inputs
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = s.previousStatsTitle, style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = prevGpaText,
                                onValueChange = { txt ->
                                    prevGpaText = txt
                                    val g = (parseLocalizedDouble(txt) ?: 0.0).coerceIn(0.0, settings.maxGpaScale)
                                    val c = (parseLocalizedDouble(prevCreditsText) ?: 0.0).coerceAtLeast(0.0)
                                    onUpdatePreviousStats(g, c)
                                },
                                label = { Text(s.previousGpaLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = prevCreditsText,
                                onValueChange = { txt ->
                                    prevCreditsText = txt
                                    val g = (parseLocalizedDouble(prevGpaText) ?: 0.0).coerceIn(0.0, settings.maxGpaScale)
                                    val c = (parseLocalizedDouble(txt) ?: 0.0).coerceAtLeast(0.0)
                                    onUpdatePreviousStats(g, c)
                                },
                                label = { Text(s.previousCreditsLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Course Breakdown
            item {
                Text(
                    text = s.courseGpaBreakdown,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (data.courses.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Text(
                            text = s.noGpaData,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(data.courses, key = { it.id }) { course ->
                    val res = gpaSummary.courseResults.firstOrNull { it.course.id == course.id }
                    val gradeColor = when {
                        res == null || res.usedPercent == null -> MaterialTheme.colorScheme.onSurfaceVariant
                        res.passed -> if (isDark) StatusColors.SuccessDark else StatusColors.SuccessLight
                        else -> if (isDark) StatusColors.DangerDark else StatusColors.DangerLight
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.clickable { onCourseClick(course.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Switch(
                                checked = course.includeInGpa,
                                onCheckedChange = { onToggleCourseInGpa(course.id, it) }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = course.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (!course.includeInGpa) {
                                        s.excludedFromGpa
                                    } else {
                                        "${fmt(course.credits)} ${s.creditsShort} • ${res?.usedPercent?.let { "${fmt(it)}%" } ?: "—"}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (course.includeInGpa && res?.usedPercent != null) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = res.letter,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = gradeColor
                                    )
                                    Text(
                                        text = fmt(res.gradePoints, 2, false),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                Text(
                                    text = "—",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Grading Scale overview
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = s.gpaScaleTitle, style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = { showScaleEditor = true }) {
                                Icon(Icons.Rounded.Edit, contentDescription = s.editGpaScale, modifier = Modifier.size(20.dp))
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            settings.gpaScale.sortedByDescending { it.minPercent }.forEach { entry ->
                                MiniMetricTile(
                                    label = "≥${fmt(entry.minPercent)}% → ${fmt(entry.points, 2)}",
                                    value = entry.letter,
                                    valueColor = if (entry.points == 0.0) {
                                        if (isDark) StatusColors.DangerDark else StatusColors.DangerLight
                                    } else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showScaleEditor) {
        GpaScaleEditorDialog(
            initialMaxGpa = settings.maxGpaScale,
            initialScale = settings.gpaScale,
            onDismiss = { showScaleEditor = false },
            onSave = { maxG, entries ->
                onUpdateGpaScale(maxG, entries)
                showScaleEditor = false
            },
            onReset = {
                onResetGpaScale()
                showScaleEditor = false
            }
        )
    }
}
