package com.ugc.app.calc

import com.ugc.app.model.CategoryDistribution
import com.ugc.app.model.Course
import com.ugc.app.model.GpaCalcMode
import com.ugc.app.model.GpaScaleEntry
import com.ugc.app.model.GradeCategory
import com.ugc.app.model.GradeItem
import kotlin.math.abs
import kotlin.math.max

private const val EPS = 1e-6

enum class TargetStatus {
    ALREADY_ACHIEVED,
    ACHIEVABLE,
    NEEDS_BONUS,
    IMPOSSIBLE,
    IMPOSSIBLE_FINISHED
}

enum class CourseStatus {
    NO_GRADES,
    INCOMPLETE_BREAKDOWN,
    PASSED_EARLY,
    COMPLETED_PASSED,
    COMPLETED_FAILED,
    ON_TRACK,
    NEEDS_HIGH_SCORE,
    NEEDS_BONUS,
    CANNOT_PASS
}

data class ItemSummary(
    val item: GradeItem,
    val effectiveWeight: Double,
    val earnedPoints: Double,
    val percentage: Double?,
    val isGraded: Boolean
)

data class CategorySummary(
    val category: GradeCategory,
    val itemSummaries: List<ItemSummary>,
    val completedWeight: Double,
    val remainingWeight: Double,
    val earnedPoints: Double,
    val averagePercent: Double?,
    val isComplete: Boolean
)

data class TargetResult(
    val targetPercent: Double,
    val neededPoints: Double,
    val remainingRegularWeight: Double,
    val remainingBonusWeight: Double,
    val requiredAveragePercent: Double?,
    val status: TargetStatus
)

data class PendingRequirement(
    val categoryName: String,
    val itemTitle: String,
    val itemWeight: Double,
    val maxScore: Double,
    val neededWeightedPoints: Double,
    val neededRawScore: Double
)

data class CourseSummary(
    val course: Course,
    val categorySummaries: List<CategorySummary>,
    val totalRegularWeight: Double,
    val totalBonusWeight: Double,
    val completedWeight: Double,
    val remainingWeight: Double,
    val earnedRegularPoints: Double,
    val earnedBonusPoints: Double,
    val remainingBonusPoints: Double,
    val currentEarnedTotal: Double,
    val lostPoints: Double,
    val currentAveragePercent: Double?,
    val projectedFinalGrade: Double?,
    val maxPossibleRegular: Double,
    val maxPossibleWithBonus: Double,
    val passTarget: TargetResult,
    val status: CourseStatus,
    val singlePendingRequirement: PendingRequirement?,
    val isBreakdownBalanced: Boolean,
    val isCompleted: Boolean
)

data class GpaCourseResult(
    val course: Course,
    val summary: CourseSummary,
    val usedPercent: Double?,
    val letter: String,
    val gradePoints: Double,
    val qualityPoints: Double,
    val passed: Boolean
)

data class GpaSummary(
    val mode: GpaCalcMode,
    val courseResults: List<GpaCourseResult>,
    val semesterCredits: Double,
    val semesterQualityPoints: Double,
    val semesterGpa: Double?,
    val previousCredits: Double,
    val previousGpa: Double,
    val cumulativeCredits: Double,
    val cumulativeGpa: Double?,
    val maxGpaScale: Double
)

object GradeCalculator {

    fun calculateCategory(category: GradeCategory): CategorySummary {
        val safeWeight = max(0.0, category.weight)
        val validItems = category.items.filter { it.maxScore > 0.0 }

        if (validItems.isEmpty()) {
            return CategorySummary(
                category = category,
                itemSummaries = emptyList(),
                completedWeight = 0.0,
                remainingWeight = safeWeight,
                earnedPoints = 0.0,
                averagePercent = null,
                isComplete = false
            )
        }

        val totalMax = validItems.sumOf { it.maxScore }
        val summaries = validItems.map { item ->
            val effectiveWeight = when {
                validItems.size == 1 -> safeWeight
                category.distribution == CategoryDistribution.BY_MAX_SCORE && totalMax > EPS ->
                    safeWeight * (item.maxScore / totalMax)
                else -> safeWeight / validItems.size
            }
            val score = item.score
            if (score != null) {
                val safeScore = max(0.0, score)
                val ratio = safeScore / item.maxScore
                val earned = ratio * effectiveWeight
                ItemSummary(
                    item = item,
                    effectiveWeight = effectiveWeight,
                    earnedPoints = earned,
                    percentage = ratio * 100.0,
                    isGraded = true
                )
            } else {
                ItemSummary(
                    item = item,
                    effectiveWeight = effectiveWeight,
                    earnedPoints = 0.0,
                    percentage = null,
                    isGraded = false
                )
            }
        }

        val completedWeight = summaries.filter { it.isGraded }.sumOf { it.effectiveWeight }
        val remainingWeight = max(0.0, safeWeight - completedWeight)
        val earnedPoints = summaries.filter { it.isGraded }.sumOf { it.earnedPoints }
        val averagePercent = if (completedWeight > EPS) (earnedPoints / completedWeight) * 100.0 else null
        val isComplete = remainingWeight <= 1e-4

        return CategorySummary(
            category = category,
            itemSummaries = summaries,
            completedWeight = completedWeight,
            remainingWeight = remainingWeight,
            earnedPoints = earnedPoints,
            averagePercent = averagePercent,
            isComplete = isComplete
        )
    }

    fun calculateTarget(
        targetPercent: Double,
        currentEarnedTotal: Double,
        remainingRegularWeight: Double,
        remainingBonusWeight: Double
    ): TargetResult {
        val needed = targetPercent - currentEarnedTotal
        if (needed <= EPS) {
            return TargetResult(
                targetPercent = targetPercent,
                neededPoints = 0.0,
                remainingRegularWeight = remainingRegularWeight,
                remainingBonusWeight = remainingBonusWeight,
                requiredAveragePercent = 0.0,
                status = TargetStatus.ALREADY_ACHIEVED
            )
        }

        if (remainingRegularWeight <= 1e-4) {
            val status = if (needed <= remainingBonusWeight + 1e-4) {
                TargetStatus.NEEDS_BONUS
            } else {
                TargetStatus.IMPOSSIBLE_FINISHED
            }
            return TargetResult(
                targetPercent = targetPercent,
                neededPoints = needed,
                remainingRegularWeight = 0.0,
                remainingBonusWeight = remainingBonusWeight,
                requiredAveragePercent = null,
                status = status
            )
        }

        val requiredAvg = (needed / remainingRegularWeight) * 100.0
        val status = when {
            needed <= remainingRegularWeight + 1e-4 -> TargetStatus.ACHIEVABLE
            needed <= remainingRegularWeight + remainingBonusWeight + 1e-4 -> TargetStatus.NEEDS_BONUS
            else -> TargetStatus.IMPOSSIBLE
        }

        return TargetResult(
            targetPercent = targetPercent,
            neededPoints = needed,
            remainingRegularWeight = remainingRegularWeight,
            remainingBonusWeight = remainingBonusWeight,
            requiredAveragePercent = requiredAvg,
            status = status
        )
    }

    fun calculateCourse(course: Course): CourseSummary {
        val categorySummaries = course.categories.map { calculateCategory(it) }
        val regularSummaries = categorySummaries.filter { !it.category.isBonus }
        val bonusSummaries = categorySummaries.filter { it.category.isBonus }

        val totalRegularWeight = regularSummaries.sumOf { max(0.0, it.category.weight) }
        val totalBonusWeight = bonusSummaries.sumOf { max(0.0, it.category.weight) }

        val completedWeight = regularSummaries.sumOf { it.completedWeight }
        val remainingWeight = regularSummaries.sumOf { it.remainingWeight }

        val earnedRegularPoints = regularSummaries.sumOf { it.earnedPoints }
        val earnedBonusPoints = bonusSummaries.sumOf { it.earnedPoints }
        val remainingBonusPoints = bonusSummaries.sumOf { it.remainingWeight }

        val currentEarnedTotal = earnedRegularPoints + earnedBonusPoints
        val lostPoints = max(0.0, completedWeight - earnedRegularPoints)

        val currentAveragePercent = if (completedWeight > EPS) {
            (earnedRegularPoints / completedWeight) * 100.0
        } else {
            null
        }

        val isBreakdownBalanced = totalRegularWeight > EPS && abs(totalRegularWeight - 100.0) <= 0.05
        val isCompleted = totalRegularWeight > EPS && remainingWeight <= 1e-4

        val projectedFinalGrade = when {
            isCompleted -> currentEarnedTotal
            completedWeight > EPS -> (earnedRegularPoints / completedWeight) * totalRegularWeight + earnedBonusPoints
            earnedBonusPoints > EPS -> earnedBonusPoints
            else -> null
        }

        val maxPossibleRegular = earnedRegularPoints + remainingWeight
        val maxPossibleWithBonus = currentEarnedTotal + remainingWeight + remainingBonusPoints

        val passTarget = calculateTarget(
            targetPercent = course.passingThreshold,
            currentEarnedTotal = currentEarnedTotal,
            remainingRegularWeight = remainingWeight,
            remainingBonusWeight = remainingBonusPoints
        )

        val pendingRegularItems = regularSummaries.flatMap { catSum ->
            catSum.itemSummaries.filter { !it.isGraded }.map { itemSum ->
                Triple(catSum.category.name, itemSum, catSum)
            }
        }
        val emptyPendingCategories = regularSummaries.filter { it.itemSummaries.isEmpty() && it.remainingWeight > EPS }

        val singlePendingRequirement = if (
            passTarget.status == TargetStatus.ACHIEVABLE &&
            pendingRegularItems.size == 1 &&
            emptyPendingCategories.isEmpty()
        ) {
            val (catName, pendingItem, _) = pendingRegularItems.first()
            val reqRatio = if (pendingItem.effectiveWeight > EPS) {
                passTarget.neededPoints / pendingItem.effectiveWeight
            } else {
                0.0
            }
            PendingRequirement(
                categoryName = catName,
                itemTitle = pendingItem.item.title,
                itemWeight = pendingItem.effectiveWeight,
                maxScore = pendingItem.item.maxScore,
                neededWeightedPoints = passTarget.neededPoints,
                neededRawScore = reqRatio * pendingItem.item.maxScore
            )
        } else {
            null
        }

        val status = when {
            course.categories.isEmpty() || (completedWeight <= EPS && earnedBonusPoints <= EPS) ->
                CourseStatus.NO_GRADES
            isCompleted && currentEarnedTotal + 1e-4 >= course.passingThreshold ->
                CourseStatus.COMPLETED_PASSED
            !isBreakdownBalanced && remainingWeight <= 1e-4 ->
                CourseStatus.INCOMPLETE_BREAKDOWN
            isCompleted ->
                CourseStatus.COMPLETED_FAILED
            currentEarnedTotal + 1e-4 >= course.passingThreshold ->
                CourseStatus.PASSED_EARLY
            passTarget.status == TargetStatus.NEEDS_BONUS ->
                CourseStatus.NEEDS_BONUS
            passTarget.status == TargetStatus.IMPOSSIBLE ->
                CourseStatus.CANNOT_PASS
            (passTarget.requiredAveragePercent ?: 0.0) >= 80.0 ->
                CourseStatus.NEEDS_HIGH_SCORE
            else ->
                CourseStatus.ON_TRACK
        }

        return CourseSummary(
            course = course,
            categorySummaries = categorySummaries,
            totalRegularWeight = totalRegularWeight,
            totalBonusWeight = totalBonusWeight,
            completedWeight = completedWeight,
            remainingWeight = remainingWeight,
            earnedRegularPoints = earnedRegularPoints,
            earnedBonusPoints = earnedBonusPoints,
            remainingBonusPoints = remainingBonusPoints,
            currentEarnedTotal = currentEarnedTotal,
            lostPoints = lostPoints,
            currentAveragePercent = currentAveragePercent,
            projectedFinalGrade = projectedFinalGrade,
            maxPossibleRegular = maxPossibleRegular,
            maxPossibleWithBonus = maxPossibleWithBonus,
            passTarget = passTarget,
            status = status,
            singlePendingRequirement = singlePendingRequirement,
            isBreakdownBalanced = isBreakdownBalanced,
            isCompleted = isCompleted
        )
    }

    fun lookupGrade(
        percent: Double,
        passingThreshold: Double,
        scale: List<GpaScaleEntry>
    ): GpaScaleEntry {
        val sorted = scale.sortedByDescending { it.minPercent }
        if (sorted.isEmpty()) {
            return if (percent + 1e-4 >= passingThreshold) GpaScaleEntry("P", passingThreshold, 4.0)
            else GpaScaleEntry("F", 0.0, 0.0)
        }
        val clamped = percent.coerceIn(0.0, 100.0)
        if (clamped + 1e-4 < passingThreshold) {
            return sorted.lastOrNull { it.points == 0.0 } ?: GpaScaleEntry("F", 0.0, 0.0)
        }
        return sorted.firstOrNull { clamped + 1e-4 >= it.minPercent } ?: sorted.last()
    }

    fun calculateGpa(
        courses: List<Course>,
        scale: List<GpaScaleEntry>,
        maxGpaScale: Double,
        mode: GpaCalcMode,
        previousGpa: Double,
        previousCredits: Double
    ): GpaSummary {
        val activeCourses = courses.filter { it.includeInGpa && it.credits > 0.0 }
        val results = activeCourses.map { course ->
            val summary = calculateCourse(course)
            val usedPercent = when (mode) {
                GpaCalcMode.PROJECTED -> summary.projectedFinalGrade
                GpaCalcMode.SECURED -> if (summary.completedWeight > EPS || summary.earnedBonusPoints > EPS) {
                    summary.currentEarnedTotal
                } else {
                    null
                }
            }
            if (usedPercent == null) {
                GpaCourseResult(
                    course = course,
                    summary = summary,
                    usedPercent = null,
                    letter = "—",
                    gradePoints = 0.0,
                    qualityPoints = 0.0,
                    passed = false
                )
            } else {
                val entry = lookupGrade(usedPercent, course.passingThreshold, scale)
                val safePoints = entry.points.coerceIn(0.0, maxGpaScale)
                GpaCourseResult(
                    course = course,
                    summary = summary,
                    usedPercent = usedPercent,
                    letter = entry.letter,
                    gradePoints = safePoints,
                    qualityPoints = safePoints * course.credits,
                    passed = usedPercent + 1e-4 >= course.passingThreshold
                )
            }
        }

        val counted = results.filter { it.usedPercent != null }
        val semesterCredits = counted.sumOf { it.course.credits }
        val semesterQualityPoints = counted.sumOf { it.qualityPoints }
        val semesterGpa = if (semesterCredits > EPS) semesterQualityPoints / semesterCredits else null

        val safePrevCredits = max(0.0, previousCredits)
        val safePrevGpa = previousGpa.coerceIn(0.0, maxGpaScale)
        val cumulativeCredits = safePrevCredits + semesterCredits
        val cumulativeGpa = if (cumulativeCredits > EPS && (semesterGpa != null || safePrevCredits > EPS)) {
            (safePrevGpa * safePrevCredits + semesterQualityPoints) / cumulativeCredits
        } else {
            null
        }

        return GpaSummary(
            mode = mode,
            courseResults = results,
            semesterCredits = semesterCredits,
            semesterQualityPoints = semesterQualityPoints,
            semesterGpa = semesterGpa,
            previousCredits = safePrevCredits,
            previousGpa = safePrevGpa,
            cumulativeCredits = cumulativeCredits,
            cumulativeGpa = cumulativeGpa,
            maxGpaScale = maxGpaScale
        )
    }
}
