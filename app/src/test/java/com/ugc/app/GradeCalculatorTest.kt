package com.ugc.app

import com.ugc.app.calc.CourseStatus
import com.ugc.app.calc.GradeCalculator
import com.ugc.app.calc.TargetStatus
import com.ugc.app.model.CategoryDistribution
import com.ugc.app.model.Course
import com.ugc.app.model.GpaCalcMode
import com.ugc.app.model.GradeCategory
import com.ugc.app.model.GradeItem
import com.ugc.app.model.defaultGpaScale4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GradeCalculatorTest {

    @Test
    fun mixedEqualAndMaxScoreWithBonusAndAnyScale() {
        val course = Course(
            name = "Math 101",
            credits = 3.0,
            passingThreshold = 60.0,
            categories = listOf(
                GradeCategory(
                    name = "Quizzes",
                    weight = 15.0,
                    distribution = CategoryDistribution.EQUAL,
                    items = listOf(
                        GradeItem(title = "Q1", score = 8.0, maxScore = 10.0),
                        GradeItem(title = "Q2", score = 10.0, maxScore = 10.0),
                        GradeItem(title = "Q3", score = null, maxScore = 10.0)
                    )
                ),
                GradeCategory(
                    name = "Midterm",
                    weight = 25.0,
                    isSingleItem = true,
                    items = listOf(
                        GradeItem(title = "Midterm", score = 18.0, maxScore = 30.0)
                    )
                ),
                GradeCategory(
                    name = "Assignments",
                    weight = 20.0,
                    distribution = CategoryDistribution.BY_MAX_SCORE,
                    items = listOf(
                        GradeItem(title = "HW1", score = 9.0, maxScore = 10.0),
                        GradeItem(title = "Project", score = null, maxScore = 30.0)
                    )
                ),
                GradeCategory(
                    name = "Final",
                    weight = 40.0,
                    isSingleItem = true,
                    items = listOf(
                        GradeItem(title = "Final", score = null, maxScore = 100.0)
                    )
                ),
                GradeCategory(
                    name = "Bonus",
                    weight = 3.0,
                    isBonus = true,
                    isSingleItem = true,
                    items = listOf(
                        GradeItem(title = "Participation", score = 2.0, maxScore = 3.0)
                    )
                )
            )
        )

        val summary = GradeCalculator.calculateCourse(course)

        assertTrue(summary.isBreakdownBalanced)
        assertFalse(summary.isCompleted)
        assertEquals(40.0, summary.completedWeight, 1e-4)
        assertEquals(60.0, summary.remainingWeight, 1e-4)
        assertEquals(28.5, summary.earnedRegularPoints, 1e-4)
        assertEquals(2.0, summary.earnedBonusPoints, 1e-4)
        assertEquals(30.5, summary.currentEarnedTotal, 1e-4)
        assertEquals(11.5, summary.lostPoints, 1e-4)
        assertEquals(90.5, summary.maxPossibleWithBonus, 1e-4)
        assertEquals(73.25, summary.projectedFinalGrade!!, 1e-4)

        assertEquals(CourseStatus.ON_TRACK, summary.status)
        assertEquals(TargetStatus.ACHIEVABLE, summary.passTarget.status)
        assertEquals(29.5, summary.passTarget.neededPoints, 1e-4)
        assertEquals((29.5 / 60.0) * 100.0, summary.passTarget.requiredAveragePercent!!, 1e-4)

        val t90 = GradeCalculator.calculateTarget(90.0, summary.currentEarnedTotal, summary.remainingWeight, summary.remainingBonusPoints)
        assertEquals(TargetStatus.ACHIEVABLE, t90.status)
        assertEquals(59.5, t90.neededPoints, 1e-4)

        val t95 = GradeCalculator.calculateTarget(95.0, summary.currentEarnedTotal, summary.remainingWeight, summary.remainingBonusPoints)
        assertEquals(TargetStatus.IMPOSSIBLE, t95.status)
    }

    @Test
    fun singlePendingItemCalculatesExactRawScoreNeeded() {
        val course = Course(
            name = "Data Structures",
            passingThreshold = 60.0,
            categories = listOf(
                GradeCategory(
                    name = "Midterm",
                    weight = 50.0,
                    isSingleItem = true,
                    items = listOf(GradeItem(title = "Midterm", score = 28.0, maxScore = 50.0))
                ),
                GradeCategory(
                    name = "Final",
                    weight = 50.0,
                    isSingleItem = true,
                    items = listOf(GradeItem(title = "Final", score = null, maxScore = 100.0))
                )
            )
        )

        val summary = GradeCalculator.calculateCourse(course)
        assertNotNull(summary.singlePendingRequirement)
        val req = summary.singlePendingRequirement!!
        assertEquals("Final", req.itemTitle)
        assertEquals(32.0, req.neededWeightedPoints, 1e-4)
        assertEquals(64.0, req.neededRawScore, 1e-4)
    }

    @Test
    fun passedEarlyStatusWhenSecuredAboveThreshold() {
        val course = Course(
            name = "Management",
            passingThreshold = 60.0,
            categories = listOf(
                GradeCategory(
                    name = "Coursework",
                    weight = 65.0,
                    isSingleItem = true,
                    items = listOf(GradeItem(title = "Work", score = 62.0, maxScore = 65.0))
                ),
                GradeCategory(
                    name = "Final",
                    weight = 35.0,
                    isSingleItem = true,
                    items = listOf(GradeItem(title = "Final", score = null, maxScore = 100.0))
                )
            )
        )

        val summary = GradeCalculator.calculateCourse(course)
        assertEquals(CourseStatus.PASSED_EARLY, summary.status)
        assertEquals(TargetStatus.ALREADY_ACHIEVED, summary.passTarget.status)
        assertEquals(0.0, summary.passTarget.neededPoints, 1e-4)
    }

    @Test
    fun needsBonusAndCannotPassDetection() {
        val courseNeedsBonus = Course(
            name = "Physics",
            passingThreshold = 60.0,
            categories = listOf(
                GradeCategory(
                    name = "Midterm",
                    weight = 60.0,
                    isSingleItem = true,
                    items = listOf(GradeItem(title = "Mid", score = 18.0, maxScore = 60.0))
                ),
                GradeCategory(
                    name = "Final",
                    weight = 40.0,
                    isSingleItem = true,
                    items = listOf(GradeItem(title = "Final", score = null, maxScore = 100.0))
                ),
                GradeCategory(
                    name = "Bonus",
                    weight = 5.0,
                    isBonus = true,
                    isSingleItem = true,
                    items = listOf(GradeItem(title = "Extra", score = null, maxScore = 5.0))
                )
            )
        )
        // Earned = 18, remaining regular = 40 (max regular 58), remaining bonus = 5 (max total 63 >= 60)
        val bonusSummary = GradeCalculator.calculateCourse(courseNeedsBonus)
        assertEquals(CourseStatus.NEEDS_BONUS, bonusSummary.status)
        assertEquals(TargetStatus.NEEDS_BONUS, bonusSummary.passTarget.status)

        val impossibleCourse = courseNeedsBonus.copy(
            categories = courseNeedsBonus.categories.filterNot { it.isBonus }
        )
        val impossibleSummary = GradeCalculator.calculateCourse(impossibleCourse)
        assertEquals(CourseStatus.CANNOT_PASS, impossibleSummary.status)
        assertEquals(TargetStatus.IMPOSSIBLE, impossibleSummary.passTarget.status)
    }

    @Test
    fun completedCoursePassAndFailRespectCustomThreshold() {
        val completed = Course(
            name = "Algorithms",
            passingThreshold = 70.0,
            categories = listOf(
                GradeCategory(
                    name = "Total",
                    weight = 100.0,
                    isSingleItem = true,
                    items = listOf(GradeItem(title = "All", score = 65.0, maxScore = 100.0))
                )
            )
        )
        val failSum = GradeCalculator.calculateCourse(completed)
        assertTrue(failSum.isCompleted)
        assertEquals(CourseStatus.COMPLETED_FAILED, failSum.status)

        val passSum = GradeCalculator.calculateCourse(completed.copy(passingThreshold = 60.0))
        assertEquals(CourseStatus.COMPLETED_PASSED, passSum.status)
    }

    @Test
    fun semesterAndCumulativeGpaCalculations() {
        val c1 = Course(
            name = "Course A",
            credits = 3.0,
            passingThreshold = 60.0,
            categories = listOf(
                GradeCategory(
                    name = "All",
                    weight = 100.0,
                    isSingleItem = true,
                    items = listOf(GradeItem(title = "All", score = 92.0, maxScore = 100.0)) // A = 4.0
                )
            )
        )
        val c2 = Course(
            name = "Course B",
            credits = 4.0,
            passingThreshold = 60.0,
            categories = listOf(
                GradeCategory(
                    name = "Mid",
                    weight = 50.0,
                    isSingleItem = true,
                    items = listOf(GradeItem(title = "Mid", score = 40.0, maxScore = 50.0)) // 80% pace -> B = 3.0
                ),
                GradeCategory(
                    name = "Final",
                    weight = 50.0,
                    isSingleItem = true,
                    items = listOf(GradeItem(title = "Final", score = null, maxScore = 100.0))
                )
            )
        )
        val excluded = Course(
            name = "Excluded",
            credits = 3.0,
            includeInGpa = false,
            categories = listOf(
                GradeCategory(
                    name = "All",
                    weight = 100.0,
                    isSingleItem = true,
                    items = listOf(GradeItem(title = "All", score = 20.0, maxScore = 100.0))
                )
            )
        )

        val projected = GradeCalculator.calculateGpa(
            courses = listOf(c1, c2, excluded),
            scale = defaultGpaScale4(),
            maxGpaScale = 4.0,
            mode = GpaCalcMode.PROJECTED,
            previousGpa = 3.0,
            previousCredits = 10.0
        )
        // Semester: (3*4.0 + 4*3.0) / 7 = 24 / 7 = 3.42857
        assertEquals(7.0, projected.semesterCredits, 1e-4)
        assertEquals(24.0 / 7.0, projected.semesterGpa!!, 1e-4)
        // Cumulative: (30 + 24) / 17 = 54 / 17
        assertEquals(17.0, projected.cumulativeCredits, 1e-4)
        assertEquals(54.0 / 17.0, projected.cumulativeGpa!!, 1e-4)

        val secured = GradeCalculator.calculateGpa(
            courses = listOf(c1, c2),
            scale = defaultGpaScale4(),
            maxGpaScale = 4.0,
            mode = GpaCalcMode.SECURED,
            previousGpa = 0.0,
            previousCredits = 0.0
        )
        // c1 secured = 92% (4.0), c2 secured = 40% (F = 0.0) -> 12 / 7
        assertEquals(12.0 / 7.0, secured.semesterGpa!!, 1e-4)
    }

    @Test
    fun unbalancedBreakdownHandledGracefully() {
        val course = Course(
            name = "Draft",
            categories = listOf(
                GradeCategory(
                    name = "Midterm",
                    weight = 30.0,
                    isSingleItem = true,
                    items = listOf(GradeItem(title = "Mid", score = 24.0, maxScore = 30.0))
                )
            )
        )
        val summary = GradeCalculator.calculateCourse(course)
        assertFalse(summary.isBreakdownBalanced)
        assertEquals(CourseStatus.INCOMPLETE_BREAKDOWN, summary.status)
    }

    @Test
    fun emptyCourseReturnsNoGradesAndNullProjected() {
        val empty = Course(name = "Empty")
        val summary = GradeCalculator.calculateCourse(empty)
        assertEquals(CourseStatus.NO_GRADES, summary.status)
        assertNull(summary.projectedFinalGrade)
        assertEquals(0.0, summary.currentEarnedTotal, 1e-4)
    }
}
