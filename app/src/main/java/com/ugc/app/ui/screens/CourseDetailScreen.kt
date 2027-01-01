package com.ugc.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.SliderDefaults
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
import com.ugc.app.ui.components.cardHairlineBorder
import com.ugc.app.ui.components.fmt
import com.ugc.app.ui.components.isAppDarkTheme
import com.ugc.app.ui.components.monoChipBorder
import com.ugc.app.ui.components.monoChipColors
import com.ugc.app.ui.components.statusStyle
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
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
                            }.joinToString("  •  ")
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
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = s.deleteCourse)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { CourseHeroCard(summary = summary, isDark = isDark) }
            item { PassTrackerCard(summary = summary, isDark = isDark) }
            item {
                TargetCalculatorCard(
                    summary = summary,
                    selectedTarget = selectedTarget,
                    onSelectTarget = { selectedTarget = it }
                )
            }

            // Breakdown header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = s.breakdownTitle, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = s.weightSummaryFormat(fmt(summary.totalRegularWeight)),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { addCategoryAsBonus = true; showAddCategory = true },
                                shape = RoundedCornerShape(10.dp),
                                border = cardHairlineBorder(),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.bonus, style = MaterialTheme.typography.labelMedium)
                            }
                            Button(
                                onClick = { addCategoryAsBonus = false; showAddCategory = true },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.add, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    if (summary.totalRegularWeight > 0 && !summary.isBreakdownBalanced) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (summary.totalRegularWeight < 100.0) {
                                    "${s.breakdownWarningUnder} (${fmt(summary.totalRegularWeight)}% / 100%)"
                                } else {
                                    "${s.breakdownWarningOver} (${fmt(summary.totalRegularWeight)}%)"
                                },
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            if (course.categories.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        border = cardHairlineBorder(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = s.noCategoriesYet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = { onApplyTemplate(course.id, s.isArabic) },
                                shape = RoundedCornerShape(10.dp),
                                border = cardHairlineBorder()
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(s.applyStandardTemplate, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            items(regularCategories, key = { it.category.id }) { catSummary ->
                val isExpanded = expandedStates[catSummary.category.id] ?: true
                CategoryCard(
                    catSummary = catSummary,
                    expanded = isExpanded,
                    onToggleExpand = { expandedStates[catSummary.category.id] = !isExpanded },
                    onEditCategory = { editingCategory = catSummary.category },
                    onAddItem = { addingItemToCategory = catSummary },
                    onEditItem = { itemSum -> editingItemPair = catSummary to itemSum }
                )
            }

            if (bonusCategories.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(text = s.bonusSectionTitle, style = MaterialTheme.typography.titleMedium)
                    }
                }
                items(bonusCategories, key = { it.category.id }) { catSummary ->
                    val isExpanded = expandedStates[catSummary.category.id] ?: true
                    CategoryCard(
                        catSummary = catSummary,
                        expanded = isExpanded,
                        onToggleExpand = { expandedStates[catSummary.category.id] = !isExpanded },
                        onEditCategory = { editingCategory = catSummary.category },
                        onAddItem = { addingItemToCategory = catSummary },
                        onEditItem = { itemSum -> editingItemPair = catSummary to itemSum }
                    )
                }
            }
        }
    }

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
    isDark: Boolean
) {
    val s = LocalStrings.current
    val statusSt = statusStyle(summary.status, isDark, s)
    Card(
        shape = RoundedCornerShape(16.dp),
        border = cardHairlineBorder(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (summary.isCompleted) s.finalGrade else s.currentEarned,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${fmt(summary.currentEarnedTotal, 2)}%",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-1).sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (summary.earnedBonusPoints > 0) {
                        Text(
                            text = "${fmt(summary.earnedRegularPoints, 1)} + ${fmt(summary.earnedBonusPoints, 1)} ${s.bonus}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBadge(style = statusSt)
                    if (!summary.isCompleted && summary.projectedFinalGrade != null) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = s.projectedFinal,
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${fmt(summary.projectedFinalGrade)}%",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            PassThresholdProgressBar(
                earnedPercent = summary.currentEarnedTotal,
                projectedPercent = summary.projectedFinalGrade,
                passingThreshold = summary.course.passingThreshold,
                height = 8.dp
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
                    modifier = Modifier.weight(1f)
                )
                MiniMetricTile(
                    label = s.maxPossibleLabel,
                    value = "${fmt(summary.maxPossibleWithBonus)}%",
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
    val isPassed = summary.status == CourseStatus.PASSED_EARLY || summary.status == CourseStatus.COMPLETED_PASSED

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

    val container = if (isPassed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val fg = if (isPassed) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val border = if (isPassed) null else BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f))

    Card(
        shape = RoundedCornerShape(14.dp),
        border = border,
        colors = CardDefaults.cardColors(containerColor = container),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(st.icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
                Text(
                    text = "${s.passTrackerTitle} (${s.passLabel} $passStr%)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = fg
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = fg.copy(alpha = 0.9f)
            )
            summary.singlePendingRequirement?.let { req ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = cardHairlineBorder()
                ) {
                    Text(
                        text = s.singlePendingHint(
                            req.itemTitle,
                            fmt(req.neededRawScore, 1),
                            fmt(req.maxScore, 1),
                            fmt(req.itemWeight, 1)
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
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
    onSelectTarget: (Double) -> Unit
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

    Card(
        shape = RoundedCornerShape(14.dp),
        border = cardHairlineBorder(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                presets.forEach { preset ->
                    val isSelected = abs(selectedTarget - preset) < 0.2
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectTarget(preset) },
                        label = { Text("${fmt(preset)}%") },
                        colors = monoChipColors(),
                        border = monoChipBorder(isSelected)
                    )
                }
            }

            Slider(
                value = selectedTarget.toFloat().coerceIn(50f, 100f),
                onValueChange = { onSelectTarget(it.roundToInt().toDouble()) },
                valueRange = 50f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                )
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
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 9.dp)
            )
        }
    }
}

@Composable
private fun CategoryCard(
    catSummary: CategorySummary,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onEditCategory: () -> Unit,
    onAddItem: () -> Unit,
    onEditItem: (ItemSummary) -> Unit
) {
    val s = LocalStrings.current
    val cat = catSummary.category
    val firstItemSummary = catSummary.itemSummaries.firstOrNull()

    Card(
        shape = RoundedCornerShape(14.dp),
        border = cardHairlineBorder(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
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
                    .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(50))
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                    val sub = if (cat.isSingleItem && firstItemSummary != null) {
                        val itm = firstItemSummary.item
                        if (firstItemSummary.isGraded) {
                            "${fmt(itm.score!!)} / ${fmt(itm.maxScore)} (${fmt(firstItemSummary.percentage!!)}%)"
                        } else {
                            "${s.pending}  •  ${s.maxScore} ${fmt(itm.maxScore)}"
                        }
                    } else {
                        val distText = if (cat.distribution == CategoryDistribution.EQUAL) s.distEqual else s.distByMaxScore
                        "${s.weight}: ${fmt(cat.weight)}%  •  $distText"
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
                        color = if (catSummary.completedWeight > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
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

            if (!cat.isSingleItem) {
                AnimatedVisibility(visible = expanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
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
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { onEditItem(itemSum) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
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
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        } else {
                                            Text(
                                                text = s.enterScoreNow,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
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
