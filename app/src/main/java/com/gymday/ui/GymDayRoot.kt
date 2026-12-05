package com.gymday.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gymday.ui.home.HomeScreen
import com.gymday.ui.importplan.ImportPlanScreen
import com.gymday.ui.nutrition.NutritionScreen
import com.gymday.ui.settings.SettingsScreen
import com.gymday.ui.theme.GymDayTheme
import com.gymday.ui.workout.WorkoutScreen

@Composable
fun GymDayRoot() {
    val nav = rememberNavController()
    val activity = LocalContext.current
    val startDay = remember { activity.getIntentDay() }
    GymDayTheme {
        NavHost(navController = nav, startDestination = if (startDay != null) "workout/$startDay" else "home") {
            composable("home") {
                HomeScreen(
                    onOpenDay = { nav.navigate("workout/$it") },
                    onNutrition = { nav.navigate("nutrition") },
                    onImportPlan = { nav.navigate("import") },
                    onSettings = { nav.navigate("settings") }
                )
            }
            composable("workout/{day}", arguments = listOf(navArgument("day") { type = NavType.IntType })) {
                WorkoutScreen(day = it.arguments?.getInt("day") ?: 1, onBack = { nav.popBackStack() })
            }
            composable("nutrition") { NutritionScreen(onBack = { nav.popBackStack() }) }
            composable("import") { ImportPlanScreen(onBack = { nav.popBackStack() }) }
            composable("settings") { SettingsScreen(onBack = { nav.popBackStack() }) }
        }
    }
}

private fun android.content.Context.getIntentDay(): Int? {
    val uri = (this as? android.app.Activity)?.intent?.data ?: return null
    return uri.lastPathSegment?.toIntOrNull()?.takeIf { it in 1..7 }
}
