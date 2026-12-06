package com.gymday.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gymday.data.UserProfile
import com.gymday.ui.home.HomeScreen
import com.gymday.ui.importplan.ImportPlanScreen
import com.gymday.ui.nutrition.NutritionScreen
import com.gymday.ui.onboarding.OnboardingScreen
import com.gymday.ui.planner.PlannerScreen
import com.gymday.ui.settings.SettingsScreen
import com.gymday.ui.theme.GymDayTheme
import com.gymday.ui.workout.WorkoutScreen

@Composable
fun GymDayRoot() {
    val nav = rememberNavController()
    val activity = LocalContext.current
    val preferences = remember { activity.getSharedPreferences("gymday_appearance", android.content.Context.MODE_PRIVATE) }
    var themeMode by remember { mutableStateOf(preferences.getString("theme_mode", "system") ?: "system") }
    val startDay = remember { activity.getIntentDay() }
    val onboarded = remember { UserProfile.isOnboarded(activity) }

    fun changeTheme(mode: String) {
        themeMode = mode
        preferences.edit().putString("theme_mode", mode).apply()
    }

    val start = when {
        !onboarded -> "onboarding"
        startDay != null -> "workout/$startDay"
        else -> "planner"
    }

    GymDayTheme(themeMode) {
        NavHost(navController = nav, startDestination = start) {
            composable("onboarding") {
                OnboardingScreen(onFinish = {
                    nav.navigate("planner") { popUpTo("onboarding") { inclusive = true } }
                })
            }
            composable("planner") {
                PlannerScreen(
                    themeMode = themeMode,
                    onThemeChange = ::changeTheme,
                    onSettings = { nav.navigate("settings") },
                    onNutrition = { nav.navigate("nutrition") }
                )
            }
            composable("home") {
                HomeScreen(
                    onOpenDay = { nav.navigate("workout/$it") },
                    onNutrition = { nav.navigate("nutrition") },
                    onImportPlan = { nav.navigate("import") },
                    onSettings = { nav.navigate("settings") },
                    themeMode = themeMode,
                    onThemeChange = ::changeTheme
                )
            }
            composable("workout/{day}", arguments = listOf(navArgument("day") { type = NavType.IntType })) {
                WorkoutScreen(day = it.arguments?.getInt("day") ?: 1, onBack = { nav.popBackStack() })
            }
            composable("nutrition") { NutritionScreen(onBack = { nav.popBackStack() }) }
            composable("import") { ImportPlanScreen(onBack = { nav.popBackStack() }) }
            composable("settings") {
                SettingsScreen(
                    onBack = { nav.popBackStack() },
                    themeMode = themeMode,
                    onThemeChange = ::changeTheme
                )
            }
        }
    }
}

private fun android.content.Context.getIntentDay(): Int? {
    val uri = (this as? android.app.Activity)?.intent?.data ?: return null
    return uri.lastPathSegment?.toIntOrNull()?.takeIf { it in 1..7 }
}
