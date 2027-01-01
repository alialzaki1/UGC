package com.ugc.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugc.app.calc.CategorySummary
import com.ugc.app.calc.CourseStatus
import com.ugc.app.calc.CourseSummary
import com.ugc.app.calc.GradeCalculator
import com.ugc.app.calc.ItemSummary
import com.ugc.app.calc.TargetStatus
import com.ugc.app.i18n.LocalStrings
import com.ugc.app.model.CategoryDistribution
import com.ugc.app.model.Course
import com.ugc.app.model.GradeCategory
import com.ugc.app.model.GradeItem
import com.ugc.app.ui.components.CategoryEditorDialog
import com.ugc.app.ui.components.ConfirmDeleteDialog
import com.ugc.app.ui.components.CourseEditorDialog
import com.ugc.app.ui.components.ItemEditorDialog
import com.ugc.app.ui.components.MiniMetricTile
import com.ugc.app.ui.components.PassThresholdProgressBar
import com.ugc.app.ui.components.StatusBadge
import com.ugc.app.ui.components.courseAccentColor
import com.ugc.app.ui.components.fmt
import com.ugc.app.ui.components.isAppDarkTheme
import com.ugc.app.ui.components.statusStyle
import com.ugc.app.ui.theme.StatusColors
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CourseDetailScreen(
    course: Course,
    defaultPassThreshold: Double,
    onBack: () -> Unit,
    onUpdateCourse: (Course) -> Unit,
    onDeleteCourse: (String) -> Unit,
    onApplyTemplate: (String, Boolean) -> Unit,
    onAddCategory: (
        courseId: String,
        name: String,
        weight: Double,
        isBonus: Boolean,
        isSingleItem: Boolean,
        distribution: CategoryDistribution,
        initialScore: Double?,
        initialMaxScore: Double
    ) -> Unit,
    onUpdateCategory: (String, GradeCategory) -> Unit,
    onDeleteCategory: (String, String) -> Unit,
    onAddItem: (String, String, String, Double?, Double) -> Unit,
    onUpdateItem: (String, String, GradeItem) -> Unit,
    onDeleteItem: (String, String, String) -> Unit
) {
    val s = LocalStrings.current
    val isDark = isAppDarkTheme()
    val summary = remember(course) { GradeCalculator.calculateCourse(course) }
    val accent = courseAccentColor(course.colorIndex)
    val statusSt = statusStyle(summary.status, isDark, s)

    var showEditCourse by remember { mutableStateOf(false) }
    var showDeleteCourseConfirm by remember { mutableStateOf(false) }

    var showAddCategory by remember { mutableStateOf(false) }
    var addCategoryAsBonus by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<GradeCategory?>(null) }
    var deletingCategory by remember { mutableStateOf<GradeCategory?>(null) }

    var addingItemToCategory by remember { mutableStateOf<CategorySummary?>(null) }
    var editingItemPair by remember { mutableStateOf<Pair<CategorySummary, ItemSummary>?>(null) }

    val expandedStates = remember { mutableStateMapOf<String, Boolean>() }
    var selectedTarget by remember(course.passingThreshold) {
        mutableDoubleStateOf(80.0.coerceAtLeast(course.passingThreshold))
    }

    val regularCategories = summary.categorySummaries.filter { !it.category.isBonus }
    val bonusCategories = summary.categorySummaries.filter { it.category.isBonus }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    }
                },
                title = {
                    Column {
                        Text(
                            text = course.name,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val subtitle = buildList {
                            if (course.code.isNotBlank()) add(course.code)
                            add("${fmt(course.credits)} ${s.creditsShort}")
                            add("${s.passLabel}: ${fmt(course.passingThreshold)}%")
                        }.joinToString(" • ")
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showEditCourse = true }) {
                        Icon(Icons.Rounded.Edit, contentDescription = s.editCourse)
                    }
                    IconButton(onClick = { showDeleteCourseConfirm = true }) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = s.deleteCourse,
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Hero Summary Card
            item {
                CourseHeroCard(summary = summary, accent = accent, isDark = isDark)
            }

            // 2. Remaining-to-Pass Tracker Card
            item {
                PassTrackerCard(summary = summary, isDark = isDark)
            }

            // 3. Target Grade Simulator Card
            item {
                TargetCalculatorCard(
                    summary = summary,
                    selectedTarget = selectedTarget,
                    onSelectTarget = { selectedTarget = it },
                    isDark = isDark
                )
            }

            // 4. Breakdown Header & Weight Warning
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = s.breakdownTitle,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = s.weightSummaryFormat(fmt(summary.totalRegularWeight)),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (summary.isBreakdownBalanced || summary.totalRegularWeight == 0.0)
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                else if (isDark) StatusColors.WarningDark else StatusColors.WarningLight
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { addCategoryAsBonus = true; showAddCategory = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.bonus, style = MaterialTheme.typography.labelMedium)
                            }
                            Button(
                                onClick = { addCategoryAsBonus = false; showAddCategory = true },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.add, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    if (summary.totalRegularWeight > 0 && !summary.isBreakdownBalanced) {
                        val warnColor = if (isDark) StatusColors.WarningDark else StatusColors.WarningLight
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(warnColor.copy(alpha = if (isDark) 0.16f else 0.11f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = warnColor, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (summary.totalRegularWeight < 100.0) {
                                    "${s.breakdownWarningUnder} (${fmt(summary.totalRegularWeight)}% / 100%)"
                                } else {
                                    "${s.breakdownWarningOver} (${fmt(summary.totalRegularWeight)}%)"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = warnColor
                            )
                        }
                    }
                }
            }

            if (course.categories.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = s.noCategoriesYet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(onClick = { onApplyTemplate(course.id, s.isArabic) }) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(s.applyStandardTemplate, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Regular Categories
            items(regularCategories, key = { it.category.id }) { catSummary ->
                val isExpanded = expandedStates[catSummary.category.id] ?: true
                CategoryCard(
                    catSummary = catSummary,
                    accent = accent,
                    isDark = isDark,
                    expanded = isExpanded,
                    onToggleExpand = { expandedStates[catSummary.category.id] = !isExpanded },
                    onEditCategory = { editingCategory = catSummary.category },
                    onDeleteCategory = { deletingCategory = catSummary.category },
                    onAddItem = { addingItemToCategory = catSummary },
                    onEditItem = { itemSum -> editingItemPair = catSummary to itemSum }
                )
            }

            // Bonus Section
            if (bonusCategories.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val bColor = if (isDark) StatusColors.BonusDark else StatusColors.BonusLight
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = bColor, modifier = Modifier.size(18.dp))
                        Text(
                            text = s.bonusSectionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = bColor
                        )
                    }
                }
                items(bonusCategories, key = { it.category.id }) { catSummary ->
                    val bColor = if (isDark) StatusColors.BonusDark else StatusColors.BonusLight
                    val isExpanded = expandedStates[catSummary.category.id] ?: true
                    CategoryCard(
                        catSummary = catSummary,
                        accent = bColor,
                        isDark = isDark,
                        expanded = isExpanded,
                        onToggleExpand = { expandedStates[catSummary.category.id] = !isExpanded },
                        onEditCategory = { editingCategory = catSummary.category },
                        onDeleteCategory = { deletingCategory = catSummary.category },
                        onAddItem = { addingItemToCategory = catSummary },
                        onEditItem = { itemSum -> editingItemPair = catSummary to itemSum }
                    )
                }
            }
        }
    }

    // Dialogs
    if (showEditCourse) {
        CourseEditorDialog(
            existing = course,
            defaultPassThreshold = defaultPassThreshold,
            defaultColorIndex = course.colorIndex,
            onDismiss = { showEditCourse = false },
            onSave = { name, code, credits, pass, colorIdx, inGpa ->
                onUpdateCourse(
                    course.copy(
                        name = name,
                        code = code,
                        credits = credits,
                        passingThreshold = pass,
                        colorIndex = colorIdx,
                        includeInGpa = inGpa
                    )
                )
                showEditCourse = false
            },
            onDelete = {
                showEditCourse = false
                showDeleteCourseConfirm = true
            }
        )
    }

    if (showDeleteCourseConfirm) {
        ConfirmDeleteDialog(
            title = s.deleteCourse,
            message = s.deleteCourseConfirm,
            onConfirm = {
                showDeleteCourseConfirm = false
                onDeleteCourse(course.id)
                onBack()
            },
            onDismiss = { showDeleteCourseConfirm = false }
        )
    }

    if (showAddCategory) {
        CategoryEditorDialog(
            existing = null,
            defaultIsBonus = addCategoryAsBonus,
            onDismiss = { showAddCategory = false },
            onSave = { name, weight, isBonus, isSingle, dist, score, maxS ->
                onAddCategory(course.id, name, weight, isBonus, isSingle, dist, score, maxS)
                showAddCategory = false
            }
        )
    }

    editingCategory?.let { existingCat ->
        CategoryEditorDialog(
            existing = existingCat,
            defaultIsBonus = existingCat.isBonus,
            onDismiss = { editingCategory = null },
            onSave = { name, weight, isBonus, isSingle, dist, score, maxS ->
                val updatedItems = if (isSingle) {
                    val existingFirst = existingCat.items.firstOrNull()
                    listOf(
                        GradeItem(
                            id = existingFirst?.id ?: java.util.UUID.randomUUID().toString(),
                            title = name,
                            score = score,
                            maxScore = maxS
                        )
                    )
                } else {
                    existingCat.items
                }
                onUpdateCategory(
                    course.id,
                    existingCat.copy(
                        name = name,
                        weight = weight,
                        isBonus = isBonus,
                        isSingleItem = isSingle,
                        distribution = dist,
                        items = updatedItems
                    )
                )
                editingCategory = null
            },
            onDelete = {
                val toDel = existingCat
                editingCategory = null
                deletingCategory = toDel
            }
        )
    }

    deletingCategory?.let { cat ->
        ConfirmDeleteDialog(
            title = s.deleteCategory,
            message = s.deleteCategoryConfirm,
            onConfirm = {
                onDeleteCategory(course.id, cat.id)
                deletingCategory = null
            },
            onDismiss = { deletingCategory = null }
        )
    }

    addingItemToCategory?.let { catSum ->
        val nextNum = catSum.category.items.size + 1
        val defaultMax = catSum.category.items.lastOrNull()?.maxScore ?: 10.0
        val hintWeight = if (catSum.category.distribution == CategoryDistribution.EQUAL) {
            catSum.category.weight / nextNum
        } else null
        ItemEditorDialog(
            existing = null,
            defaultMaxScore = defaultMax,
            effectiveWeightHint = hintWeight,
            onDismiss = { addingItemToCategory = null },
            onSave = { title, score, maxS ->
                onAddItem(course.id, catSum.category.id, title, score, maxS)
                addingItemToCategory = null
            }
        )
    }

    editingItemPair?.let { (catSum, itemSum) ->
        ItemEditorDialog(
            existing = itemSum.item,
            defaultMaxScore = itemSum.item.maxScore,
            effectiveWeightHint = itemSum.effectiveWeight,
            onDismiss = { editingItemPair = null },
            onSave = { title, score, maxS ->
                onUpdateItem(
                    course.id,
                    catSum.category.id,
                    itemSum.item.copy(title = title, score = score, maxScore = maxS)
                )
                editingItemPair = null
            },
            onDelete = if (catSum.category.isSingleItem) null else {
                {
                    onDeleteItem(course.id, catSum.category.id, itemSum.item.id)
                    editingItemPair = null
                }
            }
        )
    }
}

@Composable
private fun CourseHeroCard(
    summary: CourseSummary,
    accent: Color,
    isDark: Boolean
) {
    val s = LocalStrings.current
    val statusSt = statusStyle(summary.status, isDark, s)
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 1.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = if (summary.isCompleted) s.finalGrade else s.currentEarned,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${fmt(summary.currentEarnedTotal, 2)}%",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusSt.color
                    )
                    if (summary.earnedBonusPoints > 0) {
                        Text(
                            text = "${fmt(summary.earnedRegularPoints, 1)} + ${fmt(summary.earnedBonusPoints, 1)} ${s.bonus}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isDark) StatusColors.BonusDark else StatusColors.BonusLight
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(style = statusSt)
                    if (!summary.isCompleted && summary.projectedFinalGrade != null) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = s.projectedFinal,
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${fmt(summary.projectedFinalGrade)}%",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                        }
                    }
                }
            }

            PassThresholdProgressBar(
                earnedPercent = summary.currentEarnedTotal,
                projectedPercent = summary.projectedFinalGrade,
                passingThreshold = summary.course.passingThreshold,
                fillColor = statusSt.color,
                height = 11.dp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniMetricTile(
                    label = s.completedWeightLabel,
                    value = "${fmt(summary.completedWeight)}%",
                    modifier = Modifier.weight(1f)
                )
                MiniMetricTile(
                    label = s.remainingWeightLabel,
                    value = "${fmt(summary.remainingWeight)}%",
                    modifier = Modifier.weight(1f)
                )
                MiniMetricTile(
                    label = s.lostPointsLabel,
                    value = fmt(summary.lostPoints),
                    valueColor = if (summary.lostPoints > 0) {
                        if (isDark) StatusColors.DangerDark else StatusColors.DangerLight
                    } else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                MiniMetricTile(
                    label = s.maxPossibleLabel,
                    value = "${fmt(summary.maxPossibleWithBonus)}%",
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PassTrackerCard(
    summary: CourseSummary,
    isDark: Boolean
) {
    val s = LocalStrings.current
    val st = statusStyle(summary.status, isDark, s)
    val passTarget = summary.passTarget
    val passStr = fmt(summary.course.passingThreshold)

    val message = when (summary.status) {
        CourseStatus.NO_GRADES -> s.neededToPassFormat(
            passStr,
            fmt(summary.remainingWeight),
            if (summary.remainingWeight > 0) fmt((summary.course.passingThreshold / summary.remainingWeight) * 100.0) else "—"
        )
        CourseStatus.PASSED_EARLY -> s.passedEarlyMsg(fmt(summary.currentEarnedTotal))
        CourseStatus.COMPLETED_PASSED -> s.completedPassedMsg(fmt(summary.currentEarnedTotal))
        CourseStatus.COMPLETED_FAILED -> s.completedFailedMsg(
            fmt(summary.currentEarnedTotal),
            fmt((summary.course.passingThreshold - summary.currentEarnedTotal).coerceAtLeast(0.0))
        )
        CourseStatus.NEEDS_BONUS -> s.needsBonusPassMsg(fmt(passTarget.neededPoints), fmt(summary.remainingWeight))
        CourseStatus.CANNOT_PASS -> s.cannotPassMsg(fmt(passTarget.neededPoints), fmt(summary.maxPossibleWithBonus))
        CourseStatus.ON_TRACK, CourseStatus.NEEDS_HIGH_SCORE, CourseStatus.INCOMPLETE_BREAKDOWN -> {
            if (passTarget.status == TargetStatus.ALREADY_ACHIEVED) {
                s.passedEarlyMsg(fmt(summary.currentEarnedTotal))
            } else {
                s.neededToPassFormat(
                    fmt(passTarget.neededPoints),
                    fmt(summary.remainingWeight),
                    passTarget.requiredAveragePercent?.let { fmt(it) } ?: "—"
                )
            }
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = st.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(st.icon, contentDescription = null, tint = st.color, modifier = Modifier.size(20.dp))
                Text(
                    text = "${s.passTrackerTitle} (${s.passLabel} $passStr%)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = st.color
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            summary.singlePendingRequirement?.let { req ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.5f else 0.85f)
                ) {
                    Text(
                        text = s.singlePendingHint(
                            req.itemTitle,
                            fmt(req.neededRawScore, 1),
                            fmt(req.maxScore, 1),
                            fmt(req.itemWeight, 1)
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = st.color,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TargetCalculatorCard(
    summary: CourseSummary,
    selectedTarget: Double,
    onSelectTarget: (Double) -> Unit,
    isDark: Boolean
) {
    val s = LocalStrings.current
    val presets = remember(summary.course.passingThreshold) {
        listOf(summary.course.passingThreshold, 70.0, 80.0, 85.0, 90.0, 95.0)
            .distinct()
            .sorted()
    }
    val result = remember(summary, selectedTarget) {
        GradeCalculator.calculateTarget(
            targetPercent = selectedTarget,
            currentEarnedTotal = summary.currentEarnedTotal,
            remainingRegularWeight = summary.remainingWeight,
            remainingBonusWeight = summary.remainingBonusPoints
        )
    }
    val targetColor = when (result.status) {
        TargetStatus.ALREADY_ACHIEVED -> if (isDark) StatusColors.SuccessDark else StatusColors.SuccessLight
        TargetStatus.ACHIEVABLE -> if ((result.requiredAveragePercent ?: 0.0) >= 85.0) {
            if (isDark) StatusColors.WarningDark else StatusColors.WarningLight
        } else {
            if (isDark) StatusColors.InfoDark else StatusColors.InfoLight
        }
        TargetStatus.NEEDS_BONUS -> if (isDark) StatusColors.BonusDark else StatusColors.BonusLight
        TargetStatus.IMPOSSIBLE, TargetStatus.IMPOSSIBLE_FINISHED -> if (isDark) StatusColors.DangerDark else StatusColors.DangerLight
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = s.targetCalcTitle, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${fmt(selectedTarget)}%",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = targetColor
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                presets.forEach { preset ->
                    FilterChip(
                        selected = abs(selectedTarget - preset) < 0.2,
                        onClick = { onSelectTarget(preset) },
                        label = { Text("${fmt(preset)}%") }
                    )
                }
            }

            Slider(
                value = selectedTarget.toFloat().coerceIn(50f, 100f),
                onValueChange = { onSelectTarget(it.roundToInt().toDouble()) },
                valueRange = 50f..100f
            )

            val resultText = when (result.status) {
                TargetStatus.ALREADY_ACHIEVED -> s.targetAlreadyHit(fmt(selectedTarget))
                TargetStatus.ACHIEVABLE -> s.targetNeedAvg(
                    fmt(selectedTarget),
                    fmt(result.neededPoints),
                    fmt(result.remainingRegularWeight),
                    result.requiredAveragePercent?.let { fmt(it) } ?: "—"
                )
                TargetStatus.NEEDS_BONUS -> s.targetNeedsBonus(fmt(selectedTarget), fmt(result.neededPoints))
                TargetStatus.IMPOSSIBLE -> s.targetImpossible(fmt(selectedTarget), fmt(summary.maxPossibleWithBonus))
                TargetStatus.IMPOSSIBLE_FINISHED -> s.targetFinishedMiss(fmt(selectedTarget), fmt(result.neededPoints))
            }

            Text(
                text = resultText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = targetColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(targetColor.copy(alpha = if (isDark) 0.14f else 0.09f))
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun CategoryCard(
    catSummary: CategorySummary,
    accent: Color,
    isDark: Boolean,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onEditCategory: () -> Unit,
    onDeleteCategory: () -> Unit,
    onAddItem: () -> Unit,
    onEditItem: (ItemSummary) -> Unit
) {
    val s = LocalStrings.current
    val cat = catSummary.category
    val firstItemSummary = catSummary.itemSummaries.firstOrNull()

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (cat.isSingleItem && firstItemSummary != null) {
                            onEditItem(firstItemSummary)
                        } else {
                            onToggleExpand()
                        }
                    }
                    .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = cat.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (cat.isBonus) {
                            Text(
                                text = s.bonusWeightFormat(fmt(cat.weight)),
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                                color = accent,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(accent.copy(alpha = 0.14f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    val sub = if (cat.isSingleItem && firstItemSummary != null) {
                        val itm = firstItemSummary.item
                        if (firstItemSummary.isGraded) {
                            "${fmt(itm.score!!)} / ${fmt(itm.maxScore)} (${fmt(firstItemSummary.percentage!!)}%)"
                        } else {
                            "${s.pending} • ${s.maxScore} ${fmt(itm.maxScore)} • ${s.tapToEnterScore}"
                        }
                    } else {
                        val distText = if (cat.distribution == CategoryDistribution.EQUAL) s.distEqual else s.distByMaxScore
                        "${s.weight}: ${fmt(cat.weight)}% • $distText"
                    }
                    Text(
                        text = sub,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${fmt(catSummary.earnedPoints, 1)} / ${fmt(cat.weight)}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (catSummary.completedWeight > 0) accent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!cat.isSingleItem && catSummary.averagePercent != null) {
                        Text(
                            text = "${fmt(catSummary.averagePercent)}%",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(onClick = onEditCategory) {
                    Icon(
                        Icons.Rounded.Edit,
                        contentDescription = s.editCategory,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!cat.isSingleItem) {
                    IconButton(onClick = onToggleExpand) {
                        Icon(
                            if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Expandable items for group categories
            if (!cat.isSingleItem) {
                AnimatedVisibility(visible = expanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
                        if (catSummary.itemSummaries.isEmpty()) {
                            Text(
                                text = s.noItemsInCategory,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        } else {
                            catSummary.itemSummaries.forEach { itemSum ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                        .clickable { onEditItem(itemSum) }
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = itemSum.item.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${s.weight}: ${fmt(itemSum.effectiveWeight, 2)}%",
                                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        if (itemSum.isGraded) {
                                            Text(
                                                text = "${fmt(itemSum.item.score!!)} / ${fmt(itemSum.item.maxScore)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "+${fmt(itemSum.earnedPoints, 2)}%",
                                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                                color = accent
                                            )
                                        } else {
                                            Text(
                                                text = s.enterScoreNow,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "${s.maxScore} ${fmt(itemSum.item.maxScore)}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        TextButton(
                            onClick = onAddItem,
                            modifier = Modifier.align(Alignment.Start)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(s.addItem)
                        }
                    }
                }
            }
        }
    }
}
