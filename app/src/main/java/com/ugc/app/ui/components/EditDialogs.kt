package com.ugc.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ugc.app.i18n.LocalStrings
import com.ugc.app.model.CategoryDistribution
import com.ugc.app.model.Course
import com.ugc.app.model.GpaScaleEntry
import com.ugc.app.model.GradeCategory
import com.ugc.app.model.GradeItem
import com.ugc.app.model.defaultGpaScale4

@Composable
fun CourseEditorDialog(
    existing: Course?,
    defaultPassThreshold: Double,
    defaultColorIndex: Int,
    onDismiss: () -> Unit,
    onSave: (name: String, code: String, credits: Double, passThreshold: Double, colorIndex: Int, includeInGpa: Boolean) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val s = LocalStrings.current
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var code by remember { mutableStateOf(existing?.code ?: "") }
    var creditsText by remember { mutableStateOf(fmt(existing?.credits ?: 3.0)) }
    var passText by remember { mutableStateOf(fmt(existing?.passingThreshold ?: defaultPassThreshold)) }
    var includeInGpa by remember { mutableStateOf(existing?.includeInGpa ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = if (existing == null) s.addCourse else s.editCourse,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text(s.courseName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text(s.courseCode) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = creditsText,
                        onValueChange = { creditsText = it; errorMsg = null },
                        label = { Text(s.courseCredits) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = passText,
                        onValueChange = { passText = it; errorMsg = null },
                        label = { Text(s.passingThreshold) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = s.includeInGpa,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(checked = includeInGpa, onCheckedChange = { includeInGpa = it })
                }
                errorMsg?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val credits = parseLocalizedDouble(creditsText)
                    val pass = parseLocalizedDouble(passText)
                    when {
                        name.isBlank() -> errorMsg = s.validationNameRequired
                        credits == null || credits <= 0.0 -> errorMsg = s.validationPositiveNumber
                        pass == null || pass < 1.0 || pass > 100.0 -> errorMsg = s.validationPassRange
                        else -> onSave(
                            name.trim(),
                            code.trim(),
                            credits,
                            pass,
                            existing?.colorIndex ?: defaultColorIndex,
                            includeInGpa
                        )
                    }
                }
            ) {
                Text(s.save)
            }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
                    ) {
                        Text(s.delete, fontWeight = FontWeight.SemiBold)
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
                ) {
                    Text(s.cancel)
                }
            }
        }
    )
}

@Composable
fun CategoryEditorDialog(
    existing: GradeCategory?,
    defaultIsBonus: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        weight: Double,
        isBonus: Boolean,
        isSingleItem: Boolean,
        distribution: CategoryDistribution,
        initialScore: Double?,
        initialMaxScore: Double
    ) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val s = LocalStrings.current
    var name by remember { mutableStateOf(existing?.name ?: if (defaultIsBonus) s.bonus else "") }
    var weightText by remember { mutableStateOf(existing?.let { fmt(it.weight) } ?: if (defaultIsBonus) "5" else "20") }
    var isBonus by remember { mutableStateOf(existing?.isBonus ?: defaultIsBonus) }
    var isSingleItem by remember { mutableStateOf(existing?.isSingleItem ?: true) }
    var distribution by remember { mutableStateOf(existing?.distribution ?: CategoryDistribution.EQUAL) }
    val firstItem = existing?.items?.firstOrNull()
    var scoreText by remember { mutableStateOf(firstItem?.score?.let { fmt(it) } ?: "") }
    var maxScoreText by remember { mutableStateOf(firstItem?.let { fmt(it.maxScore) } ?: weightText) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = when {
                    existing != null -> s.editCategory
                    defaultIsBonus -> s.addBonus
                    else -> s.addCategory
                },
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text(s.categoryName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { newW ->
                        if (existing == null && maxScoreText == weightText) {
                            maxScoreText = newW
                        }
                        weightText = newW
                        errorMsg = null
                    },
                    label = { Text(s.categoryWeight) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = s.categoryType,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = isSingleItem,
                        onClick = { isSingleItem = true },
                        label = { Text(s.singleAssessment) },
                        colors = monoChipColors(),
                        border = monoChipBorder(isSingleItem),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = !isSingleItem,
                        onClick = { isSingleItem = false },
                        label = { Text(s.groupOfItems) },
                        colors = monoChipColors(),
                        border = monoChipBorder(!isSingleItem),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (isSingleItem) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = scoreText,
                            onValueChange = { scoreText = it; errorMsg = null },
                            label = { Text(s.score) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = maxScoreText,
                            onValueChange = { maxScoreText = it; errorMsg = null },
                            label = { Text(s.maxScore) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = "${s.scoreOptionalHint} • ${s.scoreSavedHint}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val w = parseLocalizedDouble(weightText)
                    val sc = parseLocalizedDouble(scoreText)
                    val mx = parseLocalizedDouble(maxScoreText)
                    if (w != null && w > 0 && sc != null && sc >= 0 && mx != null && mx > 0) {
                        val earned = (sc / mx) * w
                        Text(
                            text = "${fmt(sc)} / ${fmt(mx)} (${fmt((sc / mx) * 100)}%) → ${fmt(earned, 2)} / ${fmt(w)}%",
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                } else {
                    Text(
                        text = s.distributionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = distribution == CategoryDistribution.EQUAL,
                            onClick = { distribution = CategoryDistribution.EQUAL },
                            label = { Text(s.distEqual) },
                            colors = monoChipColors(),
                            border = monoChipBorder(distribution == CategoryDistribution.EQUAL),
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = distribution == CategoryDistribution.BY_MAX_SCORE,
                            onClick = { distribution = CategoryDistribution.BY_MAX_SCORE },
                            label = { Text(s.distByMaxScore) },
                            colors = monoChipColors(),
                            border = monoChipBorder(distribution == CategoryDistribution.BY_MAX_SCORE),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = s.isBonusCategory, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = s.bonusHint,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(checked = isBonus, onCheckedChange = { isBonus = it })
                }

                errorMsg?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val weight = parseLocalizedDouble(weightText)
                    val maxScore = parseLocalizedDouble(maxScoreText) ?: weight ?: 100.0
                    val parsedScore = if (scoreText.isBlank()) null else parseLocalizedDouble(scoreText)
                    when {
                        name.isBlank() -> errorMsg = s.validationNameRequired
                        weight == null || weight <= 0.0 -> errorMsg = s.validationPositiveNumber
                        isSingleItem && maxScore <= 0.0 -> errorMsg = s.validationPositiveNumber
                        isSingleItem && scoreText.isNotBlank() && (parsedScore == null || parsedScore < 0.0) ->
                            errorMsg = s.validationInvalidScore
                        else -> onSave(
                            name.trim(),
                            weight,
                            isBonus,
                            isSingleItem,
                            distribution,
                            if (isSingleItem) parsedScore else null,
                            maxScore
                        )
                    }
                }
            ) {
                Text(s.save)
            }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
                    ) {
                        Text(s.delete, fontWeight = FontWeight.SemiBold)
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
                ) {
                    Text(s.cancel)
                }
            }
        }
    )
}

@Composable
fun ItemEditorDialog(
    existing: GradeItem?,
    defaultMaxScore: Double,
    effectiveWeightHint: Double?,
    onDismiss: () -> Unit,
    onSave: (title: String, score: Double?, maxScore: Double) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val s = LocalStrings.current
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var scoreText by remember { mutableStateOf(existing?.score?.let { fmt(it) } ?: "") }
    var maxScoreText by remember { mutableStateOf(fmt(existing?.maxScore ?: defaultMaxScore)) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = if (existing == null) s.addItem else s.editItem,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = null },
                    label = { Text(s.itemTitle) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = scoreText,
                        onValueChange = { scoreText = it; errorMsg = null },
                        label = { Text(s.score) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxScoreText,
                        onValueChange = { maxScoreText = it; errorMsg = null },
                        label = { Text(s.maxScore) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                if (scoreText.isNotBlank()) {
                    TextButton(
                        onClick = { scoreText = "" },
                        modifier = Modifier.align(Alignment.End),
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
                    ) {
                        Text(s.clearScore)
                    }
                } else {
                    Text(
                        text = s.scoreOptionalHint,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                val sc = parseLocalizedDouble(scoreText)
                val mx = parseLocalizedDouble(maxScoreText)
                if (sc != null && sc >= 0 && mx != null && mx > 0) {
                    val pct = (sc / mx) * 100.0
                    val previewText = if (effectiveWeightHint != null && effectiveWeightHint > 0) {
                        "${fmt(sc)} / ${fmt(mx)} = ${fmt(pct)}% → ${fmt((sc / mx) * effectiveWeightHint, 2)} / ${fmt(effectiveWeightHint)}%"
                    } else {
                        "${fmt(sc)} / ${fmt(mx)} = ${fmt(pct)}%"
                    }
                    Text(
                        text = previewText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                errorMsg?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val mx = parseLocalizedDouble(maxScoreText)
                    val sc = if (scoreText.isBlank()) null else parseLocalizedDouble(scoreText)
                    when {
                        title.isBlank() -> errorMsg = s.validationNameRequired
                        mx == null || mx <= 0.0 -> errorMsg = s.validationPositiveNumber
                        scoreText.isNotBlank() && (sc == null || sc < 0.0) -> errorMsg = s.validationInvalidScore
                        else -> onSave(title.trim(), sc, mx)
                    }
                }
            ) {
                Text(s.save)
            }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
                    ) {
                        Text(s.delete, fontWeight = FontWeight.SemiBold)
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
                ) {
                    Text(s.cancel)
                }
            }
        }
    )
}

@Composable
fun GpaScaleEditorDialog(
    initialMaxGpa: Double,
    initialScale: List<GpaScaleEntry>,
    onDismiss: () -> Unit,
    onSave: (maxGpa: Double, entries: List<GpaScaleEntry>) -> Unit,
    onReset: () -> Unit
) {
    val s = LocalStrings.current
    var maxGpaText by remember { mutableStateOf(fmt(initialMaxGpa, 2)) }
    var rows by remember {
        mutableStateOf(
            initialScale.map { Triple(it.letter, fmt(it.minPercent, 1), fmt(it.points, 2)) }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(s.editGpaScale, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = maxGpaText,
                    onValueChange = { maxGpaText = it },
                    label = { Text(s.gpaScaleMaxLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(s.letterLabel, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(0.8f))
                    Text(s.minPercentLabel, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                    Text(s.pointsLabel, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                }
                rows.forEachIndexed { idx, row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = row.first,
                            onValueChange = { v ->
                                rows = rows.toMutableList().also { it[idx] = row.copy(first = v) }
                            },
                            singleLine = true,
                            modifier = Modifier.weight(0.8f)
                        )
                        OutlinedTextField(
                            value = row.second,
                            onValueChange = { v ->
                                rows = rows.toMutableList().also { it[idx] = row.copy(second = v) }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = row.third,
                            onValueChange = { v ->
                                rows = rows.toMutableList().also { it[idx] = row.copy(third = v) }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                TextButton(
                    onClick = {
                        maxGpaText = "4"
                        rows = defaultGpaScale4().map { Triple(it.letter, fmt(it.minPercent, 1), fmt(it.points, 2)) }
                        onReset()
                    }
                ) {
                    Text(s.resetDefaultScale)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val maxG = (parseLocalizedDouble(maxGpaText) ?: 4.0).coerceAtLeast(1.0)
                    val parsed = rows.mapNotNull { (l, minT, ptsT) ->
                        val minP = parseLocalizedDouble(minT) ?: return@mapNotNull null
                        val pts = parseLocalizedDouble(ptsT) ?: return@mapNotNull null
                        if (l.isBlank()) null else GpaScaleEntry(l.trim(), minP.coerceIn(0.0, 100.0), pts.coerceAtLeast(0.0))
                    }
                    if (parsed.isNotEmpty()) {
                        onSave(maxG, parsed)
                    }
                }
            ) {
                Text(s.save)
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
