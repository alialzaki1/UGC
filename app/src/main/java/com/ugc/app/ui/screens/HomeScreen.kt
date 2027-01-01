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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import com.ugc.app.ui.components.courseAccentColor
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
        topBar = {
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
        },
        floatingActionButton = {
            if (data.courses.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showAddDialog = true },
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text(s.addCourse, fontWeight = FontWeight.SemiBold) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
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
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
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
                            .padding(top = 6.dp, bottom = 2.dp),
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = s.summarySemesterGpa,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Text(
                        text = semesterGpa?.let { "${fmt(it, 2, false)} / ${fmt(maxGpaScale, 1)}" } ?: "—",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroStatBox(
                    label = s.summaryCourses,
                    value = courseCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                HeroStatBox(
                    label = s.summaryCredits,
                    value = fmt(totalCredits),
                    modifier = Modifier.weight(1f)
                )
                HeroStatBox(
                    label = s.summaryPassing,
                    value = "$safeCount / $courseCount",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HeroStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.15f))
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            color = Color.White.copy(alpha = 0.85f),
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
    val accent = courseAccentColor(summary.course.colorIndex)
    val style = statusStyle(summary.status, isDark, s)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 1.5.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(142.dp)
                    .background(accent)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = summary.course.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val meta = buildList {
                            if (summary.course.code.isNotBlank()) add(summary.course.code)
                            add("${fmt(summary.course.credits)} ${s.creditsShort}")
                            add("${s.passLabel} ${fmt(summary.course.passingThreshold)}%")
                        }.joinToString(" • ")
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${fmt(summary.currentEarnedTotal)}%",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = style.color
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
                    fillColor = style.color,
                    height = 8.dp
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
                .size(84.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.School,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
        }
        Spacer(Modifier.height(18.dp))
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
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(s.addCourse)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onLoadSample,
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(s.loadSampleData)
        }
    }
}
