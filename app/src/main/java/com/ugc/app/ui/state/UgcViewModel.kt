package com.ugc.app.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ugc.app.data.SampleData
import com.ugc.app.data.UgcRepository
import com.ugc.app.model.AppData
import com.ugc.app.model.AppLanguage
import com.ugc.app.model.AppSettings
import com.ugc.app.model.CategoryDistribution
import com.ugc.app.model.Course
import com.ugc.app.model.GpaCalcMode
import com.ugc.app.model.GpaScaleEntry
import com.ugc.app.model.GradeCategory
import com.ugc.app.model.GradeItem
import com.ugc.app.model.ThemeMode
import com.ugc.app.model.defaultGpaScale4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UgcViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UgcRepository(application.applicationContext)

    private val _state = MutableStateFlow(repository.load())
    val state: StateFlow<AppData> = _state.asStateFlow()

    private fun updateAndSave(transform: (AppData) -> AppData) {
        _state.update { current ->
            val updated = transform(current)
            viewModelScope.launch(Dispatchers.IO) {
                repository.save(updated)
            }
            updated
        }
    }

    fun toggleLanguage() {
        updateAndSave { data ->
            val next = if (data.settings.language == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
            data.copy(settings = data.settings.copy(language = next))
        }
    }

    fun setLanguage(language: AppLanguage) {
        updateAndSave { data ->
            data.copy(settings = data.settings.copy(language = language))
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        updateAndSave { data ->
            data.copy(settings = data.settings.copy(themeMode = mode))
        }
    }

    fun cycleDarkLight(currentlyDark: Boolean) {
        setThemeMode(if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK)
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        updateAndSave { data -> data.copy(settings = transform(data.settings)) }
    }

    fun setGpaMode(mode: GpaCalcMode) {
        updateSettings { it.copy(gpaCalcMode = mode) }
    }

    fun updatePreviousStats(previousGpa: Double, previousCredits: Double) {
        updateSettings { it.copy(previousGpa = previousGpa, previousCredits = previousCredits) }
    }

    fun updateGpaScale(maxGpa: Double, scale: List<GpaScaleEntry>) {
        updateSettings {
            it.copy(
                maxGpaScale = maxGpa.coerceAtLeast(1.0),
                gpaScale = scale.sortedByDescending { entry -> entry.minPercent }
            )
        }
    }

    fun resetGpaScale() {
        updateSettings { it.copy(maxGpaScale = 4.0, gpaScale = defaultGpaScale4()) }
    }

    fun addCourse(
        name: String,
        code: String,
        credits: Double,
        passingThreshold: Double,
        colorIndex: Int,
        includeInGpa: Boolean
    ): String {
        val course = Course(
            name = name.trim(),
            code = code.trim(),
            credits = credits,
            passingThreshold = passingThreshold,
            colorIndex = colorIndex,
            includeInGpa = includeInGpa
        )
        updateAndSave { data -> data.copy(courses = data.courses + course) }
        return course.id
    }

    fun updateCourse(course: Course) {
        updateAndSave { data ->
            data.copy(courses = data.courses.map { if (it.id == course.id) course else it })
        }
    }

    fun deleteCourse(courseId: String) {
        updateAndSave { data ->
            data.copy(courses = data.courses.filterNot { it.id == courseId })
        }
    }

    fun toggleCourseInGpa(courseId: String, include: Boolean) {
        updateAndSave { data ->
            data.copy(courses = data.courses.map {
                if (it.id == courseId) it.copy(includeInGpa = include) else it
            })
        }
    }

    fun applyStandardTemplate(courseId: String, isArabic: Boolean) {
        val template = if (isArabic) {
            listOf(
                GradeCategory(
                    name = "الاختبارات القصيرة",
                    weight = 15.0,
                    isSingleItem = false,
                    distribution = CategoryDistribution.EQUAL,
                    items = listOf(
                        GradeItem(title = "اختبار قصير 1", maxScore = 10.0),
                        GradeItem(title = "اختبار قصير 2", maxScore = 10.0)
                    )
                ),
                GradeCategory(
                    name = "الواجبات والمهام",
                    weight = 15.0,
                    isSingleItem = false,
                    distribution = CategoryDistribution.EQUAL,
                    items = listOf(
                        GradeItem(title = "واجب 1", maxScore = 15.0),
                        GradeItem(title = "واجب 2", maxScore = 15.0)
                    )
                ),
                GradeCategory(
                    name = "الامتحان النصفي",
                    weight = 30.0,
                    isSingleItem = true,
                    items = listOf(GradeItem(title = "الامتحان النصفي", maxScore = 30.0))
                ),
                GradeCategory(
                    name = "الامتحان النهائي",
                    weight = 40.0,
                    isSingleItem = true,
                    items = listOf(GradeItem(title = "الامتحان النهائي", maxScore = 100.0))
                )
            )
        } else {
            listOf(
                GradeCategory(
                    name = "Quizzes",
                    weight = 15.0,
                    isSingleItem = false,
                    distribution = CategoryDistribution.EQUAL,
                    items = listOf(
                        GradeItem(title = "Quiz 1", maxScore = 10.0),
                        GradeItem(title = "Quiz 2", maxScore = 10.0)
                    )
                ),
                GradeCategory(
                    name = "Assignments",
                    weight = 15.0,
                    isSingleItem = false,
                    distribution = CategoryDistribution.EQUAL,
                    items = listOf(
                        GradeItem(title = "Assignment 1", maxScore = 15.0),
                        GradeItem(title = "Assignment 2", maxScore = 15.0)
                    )
                ),
                GradeCategory(
                    name = "Midterm Exam",
                    weight = 30.0,
                    isSingleItem = true,
                    items = listOf(GradeItem(title = "Midterm Exam", maxScore = 30.0))
                ),
                GradeCategory(
                    name = "Final Exam",
                    weight = 40.0,
                    isSingleItem = true,
                    items = listOf(GradeItem(title = "Final Exam", maxScore = 100.0))
                )
            )
        }
        updateAndSave { data ->
            data.copy(courses = data.courses.map {
                if (it.id == courseId) it.copy(categories = it.categories + template) else it
            })
        }
    }

    fun addCategory(
        courseId: String,
        name: String,
        weight: Double,
        isBonus: Boolean,
        isSingleItem: Boolean,
        distribution: CategoryDistribution,
        initialScore: Double?,
        initialMaxScore: Double
    ) {
        val items = if (isSingleItem) {
            listOf(
                GradeItem(
                    title = name.trim(),
                    score = initialScore,
                    maxScore = initialMaxScore.coerceAtLeast(0.01)
                )
            )
        } else {
            emptyList()
        }
        val category = GradeCategory(
            name = name.trim(),
            weight = weight,
            isBonus = isBonus,
            isSingleItem = isSingleItem,
            distribution = distribution,
            items = items
        )
        updateAndSave { data ->
            data.copy(courses = data.courses.map {
                if (it.id == courseId) it.copy(categories = it.categories + category) else it
            })
        }
    }

    fun updateCategory(courseId: String, updatedCategory: GradeCategory) {
        updateAndSave { data ->
            data.copy(courses = data.courses.map { course ->
                if (course.id == courseId) {
                    course.copy(categories = course.categories.map {
                        if (it.id == updatedCategory.id) updatedCategory else it
                    })
                } else {
                    course
                }
            })
        }
    }

    fun deleteCategory(courseId: String, categoryId: String) {
        updateAndSave { data ->
            data.copy(courses = data.courses.map { course ->
                if (course.id == courseId) {
                    course.copy(categories = course.categories.filterNot { it.id == categoryId })
                } else {
                    course
                }
            })
        }
    }

    fun addItem(
        courseId: String,
        categoryId: String,
        title: String,
        score: Double?,
        maxScore: Double
    ) {
        val item = GradeItem(
            title = title.trim(),
            score = score,
            maxScore = maxScore.coerceAtLeast(0.01)
        )
        updateAndSave { data ->
            data.copy(courses = data.courses.map { course ->
                if (course.id == courseId) {
                    course.copy(categories = course.categories.map { cat ->
                        if (cat.id == categoryId) cat.copy(items = cat.items + item) else cat
                    })
                } else {
                    course
                }
            })
        }
    }

    fun updateItem(courseId: String, categoryId: String, updatedItem: GradeItem) {
        updateAndSave { data ->
            data.copy(courses = data.courses.map { course ->
                if (course.id == courseId) {
                    course.copy(categories = course.categories.map { cat ->
                        if (cat.id == categoryId) {
                            cat.copy(items = cat.items.map {
                                if (it.id == updatedItem.id) updatedItem else it
                            })
                        } else {
                            cat
                        }
                    })
                } else {
                    course
                }
            })
        }
    }

    fun deleteItem(courseId: String, categoryId: String, itemId: String) {
        updateAndSave { data ->
            data.copy(courses = data.courses.map { course ->
                if (course.id == courseId) {
                    course.copy(categories = course.categories.map { cat ->
                        if (cat.id == categoryId) {
                            cat.copy(items = cat.items.filterNot { it.id == itemId })
                        } else {
                            cat
                        }
                    })
                } else {
                    course
                }
            })
        }
    }

    fun loadSampleCourses() {
        updateAndSave { data ->
            val samples = SampleData.createCourses(data.settings.language == AppLanguage.AR)
            data.copy(courses = data.courses + samples)
        }
    }

    fun clearAllCourses() {
        updateAndSave { data ->
            data.copy(courses = emptyList())
        }
    }
}
