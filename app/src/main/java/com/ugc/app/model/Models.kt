package com.ugc.app.model

import kotlinx.serialization.Serializable
import java.util.UUID

fun newId(): String = UUID.randomUUID().toString()

@Serializable
enum class AppLanguage {
    AR, EN
}

@Serializable
enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

@Serializable
enum class CategoryDistribution {
    EQUAL,
    BY_MAX_SCORE
}

@Serializable
enum class GpaCalcMode {
    PROJECTED,
    SECURED
}

@Serializable
data class GradeItem(
    val id: String = newId(),
    val title: String,
    val score: Double? = null,
    val maxScore: Double = 100.0
)

@Serializable
data class GradeCategory(
    val id: String = newId(),
    val name: String,
    val weight: Double,
    val isBonus: Boolean = false,
    val isSingleItem: Boolean = false,
    val distribution: CategoryDistribution = CategoryDistribution.EQUAL,
    val items: List<GradeItem> = emptyList()
)

@Serializable
data class Course(
    val id: String = newId(),
    val name: String,
    val code: String = "",
    val credits: Double = 3.0,
    val passingThreshold: Double = 60.0,
    val colorIndex: Int = 0,
    val includeInGpa: Boolean = true,
    val categories: List<GradeCategory> = emptyList()
)

@Serializable
data class GpaScaleEntry(
    val letter: String,
    val minPercent: Double,
    val points: Double
)

@Serializable
data class AppSettings(
    val language: AppLanguage = AppLanguage.AR,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultPassingThreshold: Double = 60.0,
    val maxGpaScale: Double = 4.0,
    val previousGpa: Double = 0.0,
    val previousCredits: Double = 0.0,
    val gpaCalcMode: GpaCalcMode = GpaCalcMode.PROJECTED,
    val gpaScale: List<GpaScaleEntry> = defaultGpaScale4()
)

@Serializable
data class AppData(
    val courses: List<Course> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val initialized: Boolean = false
)

fun defaultGpaScale4(): List<GpaScaleEntry> = listOf(
    GpaScaleEntry("A", 90.0, 4.00),
    GpaScaleEntry("A-", 87.0, 3.67),
    GpaScaleEntry("B+", 84.0, 3.33),
    GpaScaleEntry("B", 80.0, 3.00),
    GpaScaleEntry("B-", 77.0, 2.67),
    GpaScaleEntry("C+", 74.0, 2.33),
    GpaScaleEntry("C", 70.0, 2.00),
    GpaScaleEntry("C-", 67.0, 1.67),
    GpaScaleEntry("D+", 64.0, 1.33),
    GpaScaleEntry("D", 60.0, 1.00),
    GpaScaleEntry("F", 0.0, 0.00)
)
