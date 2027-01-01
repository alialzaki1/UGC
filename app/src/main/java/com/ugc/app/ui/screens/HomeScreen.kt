package com.ugc.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugc.app.calc.CourseStatus
import com.ugc.app.calc.CourseSummary
import com.ugc.app.calc.GradeCalculator
import com.ugc.app.calc.TargetStatus
import com.ugc.app.i18n.LocalStrings
import com.ugc.app.model.AppData
import com.ugc.app.ui.components.BrandMarkBadge
import com.ugc.app.ui.components.CourseEditorDialog
import com.ugc.app.ui.components.PassThresholdProgressBar
import com.ugc.app.ui.components.StatusBadge
import com.ugc.app.ui.components.TopBarQuickActions
import com.ugc.app.ui.components.cardHairlineBorder
import com.ugc.app.ui.components.fmt
import com.ugc.app.ui.components.isAppDarkTheme
import com.ugc.app.ui.components.statusStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    data: AppData,
    onCourseClick: (String) -> Unit,
    onAddCourse: (name: String, code: String, credits: Double, pass: Double, colorIdx: Int, inGpa: Boolean) -> Unit,
    onLoadSample: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val s = LocalStrings.current
    val isDark = isAppDarkTheme()
    var showAddDialog by remember { mutableStateOf(false) }

    val summaries = remember(data.courses) {
        data.courses.map { GradeCalculator.calculateCourse(it) }
    }
    val gpaSummary = remember(data.courses, data.settings) {
        GradeCalculator.calculateGpa(
            courses = data.courses,
            scale = data.settings.gpaScale,
            maxGpaScale = data.settings.maxGpaScale,
            mode = data.settings.gpaCalcMode,
            previousGpa = data.settings.previousGpa,
            previousCredits = data.settings.previousCredits
        )
    }

    val totalCredits = data.courses.sumOf { it.credits }
    val safeCoursesCount = summaries.count {
        it.status == CourseStatus.PASSED_EARLY ||
            it.status == CourseStatus.COMPLETED_PASSED ||
            it.status == CourseStatus.ON_TRACK
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = { BrandMarkBadge() },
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
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        },
        floatingActionButton = {
            if (data.courses.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showAddDialog = true },
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text(s.addCourse, fontWeight = FontWeight.SemiBold) },
                    shape = RoundedCornerShape(14.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp)
                )
            }
        }
    ) { innerPadding ->
        if (data.courses.isEmpty()) {
            EmptyCoursesView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp),
                onAddClick = { showAddDialog = true },
                onLoadSample = onLoadSample
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    DashboardHeroCard(
                        courseCount = data.courses.size,
                        totalCredits = totalCredits,
                        safeCount = safeCoursesCount,
                        semesterGpa = gpaSummary.semesterGpa,
                        maxGpaScale = data.settings.maxGpaScale
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.coursesTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${s.passLabel}: ${fmt(data.settings.defaultPassingThreshold)}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(summaries, key = { it.course.id }) { summary ->
                    CourseCard(
                        summary = summary,
                        isDark = isDark,
                        onClick = { onCourseClick(summary.course.id) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        CourseEditorDialog(
            existing = null,
            defaultPassThreshold = data.settings.defaultPassingThreshold,
            defaultColorIndex = data.courses.size % 8,
            onDismiss = { showAddDialog = false },
            onSave = { name, code, credits, pass, colorIdx, inGpa ->
                onAddCourse(name, code, credits, pass, colorIdx, inGpa)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun DashboardHeroCard(
    courseCount: Int,
    totalCredits: Double,
    safeCount: Int,
    semesterGpa: Double?,
    maxGpaScale: Double
) {
    val s = LocalStrings.current
    val bg = MaterialTheme.colorScheme.primary
    val fg = MaterialTheme.colorScheme.onPrimary

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = s.summarySemesterGpa,
                        style = MaterialTheme.typography.labelMedium,
                        color = fg.copy(alpha = 0.7f)
                    )
                    Text(
                        text = semesterGpa?.let { "${fmt(it, 2, false)} / ${fmt(maxGpaScale, 1)}" } ?: "—",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = fg,
                        letterSpacing = (-0.5).sp
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.School,
                    contentDescription = null,
                    tint = fg.copy(alpha = 0.85f),
                    modifier = Modifier.size(28.dp)
                )
            }

            HorizontalDivider(color = fg.copy(alpha = 0.16f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeroStatItem(
                    label = s.summaryCourses,
                    value = courseCount.toString(),
                    fg = fg,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(
                    modifier = Modifier.height(28.dp),
                    color = fg.copy(alpha = 0.16f)
                )
                HeroStatItem(
                    label = s.summaryCredits,
                    value = fmt(totalCredits),
                    fg = fg,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(
                    modifier = Modifier.height(28.dp),
                    color = fg.copy(alpha = 0.16f)
                )
                HeroStatItem(
                    label = s.summaryPassing,
                    value = "$safeCount / $courseCount",
                    fg = fg,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HeroStatItem(
    label: String,
    value: String,
    fg: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = fg,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            color = fg.copy(alpha = 0.7f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CourseCard(
    summary: CourseSummary,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val s = LocalStrings.current
    val style = statusStyle(summary.status, isDark, s)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        border = cardHairlineBorder(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = summary.course.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val meta = buildList {
                        if (summary.course.code.isNotBlank()) add(summary.course.code)
                        add("${fmt(summary.course.credits)} ${s.creditsShort}")
                        add("${s.passLabel} ${fmt(summary.course.passingThreshold)}%")
                    }.joinToString("  •  ")
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${fmt(summary.currentEarnedTotal)}%",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (summary.isCompleted) s.finalGrade else s.currentEarned,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            PassThresholdProgressBar(
                earnedPercent = summary.currentEarnedTotal,
                projectedPercent = summary.projectedFinalGrade,
                passingThreshold = summary.course.passingThreshold,
                height = 6.dp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(style = style)
                val bottomHint = when {
                    summary.status == CourseStatus.NO_GRADES -> s.tapToEnterScore
                    summary.passTarget.status == TargetStatus.ALREADY_ACHIEVED && !summary.isCompleted ->
                        summary.projectedFinalGrade?.let { "${s.projectedFinal}: ${fmt(it)}%" } ?: ""
                    summary.isCompleted ->
                        "${s.completedWeightLabel}: ${fmt(summary.completedWeight)}%"
                    summary.passTarget.status == TargetStatus.ACHIEVABLE && summary.passTarget.requiredAveragePercent != null ->
                        "${s.passLabel}: ${fmt(summary.passTarget.neededPoints)} / ${fmt(summary.remainingWeight)} (${fmt(summary.passTarget.requiredAveragePercent)}%)"
                    else ->
                        "${s.maxPossibleLabel}: ${fmt(summary.maxPossibleWithBonus)}%"
                }
                if (bottomHint.isNotBlank()) {
                    Text(
                        text = bottomHint,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyCoursesView(
    modifier: Modifier = Modifier,
    onAddClick: () -> Unit,
    onLoadSample: () -> Unit
) {
    val s = LocalStrings.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.School,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = s.noCoursesTitle,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = s.noCoursesBody,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onAddClick,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(0.78f)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(s.addCourse)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onLoadSample,
            shape = RoundedCornerShape(12.dp),
            border = cardHairlineBorder(),
            modifier = Modifier.fillMaxWidth(0.78f)
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(s.loadSampleData)
        }
    }
}
