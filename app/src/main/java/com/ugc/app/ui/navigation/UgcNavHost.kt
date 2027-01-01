package com.ugc.app.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ugc.app.i18n.LocalStrings
import com.ugc.app.model.AppData
import com.ugc.app.ui.components.isAppDarkTheme
import com.ugc.app.ui.screens.CourseDetailScreen
import com.ugc.app.ui.screens.GpaScreen
import com.ugc.app.ui.screens.HomeScreen
import com.ugc.app.ui.screens.SettingsScreen
import com.ugc.app.ui.state.UgcViewModel

private object Routes {
    const val HOME = "home"
    const val GPA = "gpa"
    const val SETTINGS = "settings"
    const val COURSE_DETAIL = "course/{courseId}"
    fun courseDetail(id: String) = "course/$id"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun UgcNavHost(
    data: AppData,
    viewModel: UgcViewModel
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val s = LocalStrings.current
    val isDark = isAppDarkTheme()

    val tabs = listOf(
        BottomTab(Routes.HOME, s.navCourses, Icons.Rounded.Book),
        BottomTab(Routes.GPA, s.navGpa, Icons.Rounded.Calculate),
        BottomTab(Routes.SETTINGS, s.navSettings, Icons.Rounded.Settings)
    )
    val showBottomBar = currentRoute in setOf(Routes.HOME, Routes.GPA, Routes.SETTINGS)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (currentRoute != tab.route) {
                                        navController.navigate(tab.route) {
                                            popUpTo(Routes.HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    data = data,
                    onCourseClick = { id -> navController.navigate(Routes.courseDetail(id)) },
                    onAddCourse = { name, code, credits, pass, colorIdx, inGpa ->
                        val newId = viewModel.addCourse(name, code, credits, pass, colorIdx, inGpa)
                        navController.navigate(Routes.courseDetail(newId))
                    },
                    onLoadSample = { viewModel.loadSampleCourses() },
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onToggleTheme = { viewModel.cycleDarkLight(isDark) }
                )
            }

            composable(Routes.GPA) {
                GpaScreen(
                    data = data,
                    onSetMode = { viewModel.setGpaMode(it) },
                    onUpdatePreviousStats = { g, c -> viewModel.updatePreviousStats(g, c) },
                    onToggleCourseInGpa = { id, inc -> viewModel.toggleCourseInGpa(id, inc) },
                    onUpdateGpaScale = { maxG, entries -> viewModel.updateGpaScale(maxG, entries) },
                    onResetGpaScale = { viewModel.resetGpaScale() },
                    onCourseClick = { id -> navController.navigate(Routes.courseDetail(id)) },
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onToggleTheme = { viewModel.cycleDarkLight(isDark) }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    data = data,
                    onSetLanguage = { viewModel.setLanguage(it) },
                    onSetThemeMode = { viewModel.setThemeMode(it) },
                    onUpdateDefaultPass = { p -> viewModel.updateSettings { it.copy(defaultPassingThreshold = p) } },
                    onUpdateGpaScale = { maxG, entries -> viewModel.updateGpaScale(maxG, entries) },
                    onResetGpaScale = { viewModel.resetGpaScale() },
                    onLoadSample = { viewModel.loadSampleCourses() },
                    onClearAll = { viewModel.clearAllCourses() }
                )
            }

            composable(
                route = Routes.COURSE_DETAIL,
                arguments = listOf(navArgument("courseId") { type = NavType.StringType })
            ) { entry ->
                val courseId = entry.arguments?.getString("courseId")
                val course = data.courses.firstOrNull { it.id == courseId }
                if (course == null) {
                    LaunchedEffect(courseId) {
                        navController.popBackStack()
                    }
                } else {
                    CourseDetailScreen(
                        course = course,
                        defaultPassThreshold = data.settings.defaultPassingThreshold,
                        onBack = { navController.popBackStack() },
                        onUpdateCourse = { viewModel.updateCourse(it) },
                        onDeleteCourse = { viewModel.deleteCourse(it) },
                        onApplyTemplate = { id, isAr -> viewModel.applyStandardTemplate(id, isAr) },
                        onAddCategory = { cId, name, w, isBonus, isSingle, dist, score, maxS ->
                            viewModel.addCategory(cId, name, w, isBonus, isSingle, dist, score, maxS)
                        },
                        onUpdateCategory = { cId, cat -> viewModel.updateCategory(cId, cat) },
                        onDeleteCategory = { cId, catId -> viewModel.deleteCategory(cId, catId) },
                        onAddItem = { cId, catId, title, score, maxS ->
                            viewModel.addItem(cId, catId, title, score, maxS)
                        },
                        onUpdateItem = { cId, catId, item -> viewModel.updateItem(cId, catId, item) },
                        onDeleteItem = { cId, catId, itemId -> viewModel.deleteItem(cId, catId, itemId) }
                    )
                }
            }
        }
    }
}
