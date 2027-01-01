package com.ugc.app.data

import com.ugc.app.model.CategoryDistribution
import com.ugc.app.model.Course
import com.ugc.app.model.GradeCategory
import com.ugc.app.model.GradeItem

object SampleData {

    fun createCourses(isArabic: Boolean): List<Course> {
        return if (isArabic) arabicCourses() else englishCourses()
    }

    private fun arabicCourses(): List<Course> = listOf(
        Course(
            name = "هياكل البيانات",
            code = "CS215",
            credits = 3.0,
            passingThreshold = 60.0,
            colorIndex = 0,
            categories = listOf(
                GradeCategory(
                    name = "الاختبارات القصيرة",
                    weight = 15.0,
                    isSingleItem = false,
                    distribution = CategoryDistribution.EQUAL,
                    items = listOf(
                        GradeItem(title = "اختبار قصير 1", score = 8.5, maxScore = 10.0),
                        GradeItem(title = "اختبار قصير 2", score = 9.0, maxScore = 10.0),
                        GradeItem(title = "اختبار قصير 3", score = null, maxScore = 10.0)
                    )
                ),
                GradeCategory(
                    name = "الواجبات والمشروع",
                    weight = 20.0,
                    isSingleItem = false,
                    distribution = CategoryDistribution.BY_MAX_SCORE,
                    items = listOf(
                        GradeItem(title = "واجب 1", score = 9.0, maxScore = 10.0),
                        GradeItem(title = "المشروع العملي", score = null, maxScore = 30.0)
                    )
                ),
                GradeCategory(
                    name = "الامتحان النصفي",
                    weight = 25.0,
                    isSingleItem = true,
                    items = listOf(
                        GradeItem(title = "الامتحان النصفي", score = 19.5, maxScore = 25.0)
                    )
                ),
                GradeCategory(
                    name = "الامتحان النهائي",
                    weight = 40.0,
                    isSingleItem = true,
                    items = listOf(
                        GradeItem(title = "الامتحان النهائي", score = null, maxScore = 100.0)
                    )
                ),
                GradeCategory(
                    name = "مشاركة إضافية",
                    weight = 3.0,
                    isBonus = true,
                    isSingleItem = true,
                    items = listOf(
                        GradeItem(title = "درجة إضافية", score = 2.0, maxScore = 3.0)
                    )
                )
            )
        ),
        Course(
            name = "التفاضل والتكامل 1",
            code = "MATH101",
            credits = 4.0,
            passingThreshold = 60.0,
            colorIndex = 2,
            categories = listOf(
                GradeCategory(
                    name = "الاختبارات القصيرة",
                    weight = 20.0,
                    isSingleItem = false,
                    distribution = CategoryDistribution.EQUAL,
                    items = listOf(
                        GradeItem(title = "اختبار 1", score = 11.0, maxScore = 20.0),
                        GradeItem(title = "اختبار 2", score = 10.0, maxScore = 20.0)
                    )
                ),
                GradeCategory(
                    name = "الامتحان النصفي",
                    weight = 30.0,
                    isSingleItem = true,
                    items = listOf(
                        GradeItem(title = "الامتحان النصفي", score = 15.0, maxScore = 30.0)
                    )
                ),
                GradeCategory(
                    name = "الامتحان النهائي",
                    weight = 50.0,
                    isSingleItem = true,
                    items = listOf(
                        GradeItem(title = "الامتحان النهائي", score = null, maxScore = 100.0)
                    )
                )
            )
        ),
        Course(
            name = "مبادئ الإدارة",
            code = "MGT131",
            credits = 3.0,
            passingThreshold = 60.0,
            colorIndex = 1,
            categories = listOf(
                GradeCategory(
                    name = "المهام والعرض التقديمي",
                    weight = 30.0,
                    isSingleItem = false,
                    distribution = CategoryDistribution.EQUAL,
                    items = listOf(
                        GradeItem(title = "التقرير الأول", score = 14.0, maxScore = 15.0),
                        GradeItem(title = "العرض التقديمي", score = 13.5, maxScore = 15.0)
                    )
                ),
                GradeCategory(
                    name = "الامتحان النصفي",
                    weight = 35.0,
                    isSingleItem = true,
                    items = listOf(
                        GradeItem(title = "الامتحان النصفي", score = 33.0, maxScore = 35.0)
                    )
                ),
                GradeCategory(
                    name = "الامتحان النهائي",
                    weight = 35.0,
                    isSingleItem = true,
                    items = listOf(
                        GradeItem(title = "الامتحان النهائي", score = null, maxScore = 100.0)
                    )
                )
            )
        )
    )

    private fun englishCourses(): List<Course> = listOf(
        Course(
            name = "Data Structures",
            code = "CS215",
            credits = 3.0,
            passingThreshold = 60.0,
            colorIndex = 0,
            categories = listOf(
                GradeCategory(
                    name = "Quizzes",
                    weight = 15.0,
                    isSingleItem = false,
                    distribution = CategoryDistribution.EQUAL,
                    items = listOf(
                        GradeItem(title = "Quiz 1", score = 8.5, maxScore = 10.0),
                        GradeItem(title = "Quiz 2", score = 9.0, maxScore = 10.0),
                        GradeItem(title = "Quiz 3", score = null, maxScore = 10.0)
                    )
                ),
                GradeCategory(
                    name = "Assignments & Project",
                    weight = 20.0,
                    isSingleItem = false,
                    distribution = CategoryDistribution.BY_MAX_SCORE,
                    items = listOf(
                        GradeItem(title = "Homework 1", score = 9.0, maxScore = 10.0),
                        GradeItem(title = "Lab Project", score = null, maxScore = 30.0)
                    )
                ),
                GradeCategory(
                    name = "Midterm Exam",
                    weight = 25.0,
                    isSingleItem = true,
                    items = listOf(
                        GradeItem(title = "Midterm Exam", score = 19.5, maxScore = 25.0)
                    )
                ),
                GradeCategory(
                    name = "Final Exam",
                    weight = 40.0,
                    isSingleItem = true,
                    items = listOf(
                        GradeItem(title = "Final Exam", score = null, maxScore = 100.0)
                    )
                ),
                GradeCategory(
                    name = "Bonus Participation",
                    weight = 3.0,
                    isBonus = true,
                    isSingleItem = true,
                    items = listOf(
                        GradeItem(title = "Bonus Credit", score = 2.0, maxScore = 3.0)
                    )
                )
            )
        ),
        Course(
            name = "Calculus I",
            code = "MATH101",
            credits = 4.0,
            passingThreshold = 60.0,
            colorIndex = 2,
            categories = listOf(
                GradeCategory(
                    name = "Quizzes",
                    weight = 20.0,
                    isSingleItem = false,
                    distribution = CategoryDistribution.EQUAL,
                    items = listOf(
                        GradeItem(title = "Quiz 1", score = 11.0, maxScore = 20.0),
                        GradeItem(title = "Quiz 2", score = 10.0, maxScore = 20.0)
                    )
                ),
                GradeCategory(
                    name = "Midterm Exam",
                    weight = 30.0,
                    isSingleItem = true,
                    items = listOf(
                        GradeItem(title = "Midterm Exam", score = 15.0, maxScore = 30.0)
                    )
                ),
                GradeCategory(
                    name = "Final Exam",
                    weight = 50.0,
                    isSingleItem = true,
                    items = listOf(
                        GradeItem(title = "Final Exam", score = null, maxScore = 100.0)
                    )
                )
            )
        ),
        Course(
            name = "Principles of Management",
            code = "MGT131",
            credits = 3.0,
            passingThreshold = 60.0,
            colorIndex = 1,
            categories = listOf(
                GradeCategory(
                    name = "Tasks & Presentation",
                    weight = 30.0,
                    isSingleItem = false,
                    distribution = CategoryDistribution.EQUAL,
                    items = listOf(
                        GradeItem(title = "Report 1", score = 14.0, maxScore = 15.0),
                        GradeItem(title = "Presentation", score = 13.5, maxScore = 15.0)
                    )
                ),
                GradeCategory(
                    name = "Midterm Exam",
                    weight = 35.0,
                    isSingleItem = true,
                    items = listOf(
                        GradeItem(title = "Midterm Exam", score = 33.0, maxScore = 35.0)
                    )
                ),
                GradeCategory(
                    name = "Final Exam",
                    weight = 35.0,
                    isSingleItem = true,
                    items = listOf(
                        GradeItem(title = "Final Exam", score = null, maxScore = 100.0)
                    )
                )
            )
        )
    )
}
