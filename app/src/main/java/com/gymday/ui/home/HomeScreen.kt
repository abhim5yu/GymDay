package com.gymday.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gymday.ui.WorkoutViewModel
import com.gymday.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Cycles the three supported appearance modes, matching the order used in Settings. */
private fun nextThemeMode(current: String) = when (current) {
    "system" -> "light"
    "light" -> "dark"
    else -> "system"
}

/**
 * Home, rebuilt this session as a true Material 3 Bento grid: a 2-wide hero tile for the
 * previewed day, two 1x1 stat tiles (Tomorrow / Completed), a 2-wide exercise preview, and
 * two 1x1 quick-action tiles — all flat tonal surfaces, no gradients or shadows, matching the
 * reference HTML prototype's layout and the project's design system.
 */
@Composable
fun HomeScreen(
    onOpenDay: (Int) -> Unit,
    onNutrition: () -> Unit,
    onImportPlan: () -> Unit,
    onSettings: () -> Unit,
    themeMode: String,
    onThemeChange: (String) -> Unit,
    vm: WorkoutViewModel = hiltViewModel()
) {
    val dayNames = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    val today = remember {
        val cal = Calendar.getInstance()
        ((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1
    }
    val tomorrow = (today % 7) + 1
    val weekDates = remember {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7))
        List(7) { i ->
            val date = cal.clone() as Calendar
            date.add(Calendar.DAY_OF_YEAR, i)
            date.get(Calendar.DAY_OF_MONTH)
        }
    }

    // The day currently previewed in the hero card. Starts on today, but tapping any day in
    // the strip below re-points this at that day instead of navigating away immediately.
    var selectedDay by remember { mutableStateOf(today) }
    LaunchedEffect(selectedDay) { vm.selectDay(selectedDay) }

    val workouts by vm.allWorkouts.collectAsState()
    val exercises by vm.exercises.collectAsState()
    val tomorrowCount by remember(tomorrow) { vm.exerciseCountFlow(tomorrow) }.collectAsState(initial = 0)

    val selectedSplit = workouts.find { it.dayOfWeek == selectedDay }?.splitName.orEmpty()
    val tomorrowSplit = workouts.find { it.dayOfWeek == tomorrow }?.splitName.orEmpty()
    val completed = exercises.count { it.isCompleted }
    val pct = if (exercises.isEmpty()) 0f else completed.toFloat() / exercises.size
    val dateLabel = remember { SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()) }
    val hasSelectedWorkout = selectedSplit.isNotBlank() && !selectedSplit.startsWith("Rest", ignoreCase = true)
    val tomorrowIsRest = tomorrowSplit.isBlank() || tomorrowSplit.startsWith("Rest", ignoreCase = true)

    Column(
        Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Text("Gym", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 34.sp, letterSpacing = (-1.5).sp)
                Text("Day", color = NeonLime, fontWeight = FontWeight.Black, fontSize = 34.sp, letterSpacing = (-1.5).sp)
            }
            Box(
                Modifier.size(46.dp).premiumCard(16.dp).clickable { onThemeChange(nextThemeMode(themeMode)) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    when (themeMode) {
                        "light" -> Icons.Default.LightMode
                        "dark" -> Icons.Default.DarkMode
                        else -> Icons.Default.BrightnessAuto
                    },
                    contentDescription = "Change appearance (currently $themeMode)",
                    tint = TextPrimary
                )
            }
            Spacer(Modifier.width(10.dp))
            Box(
                Modifier.size(46.dp).premiumCard(16.dp).clickable(onClick = onSettings),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = TextPrimary)
            }
        }
        Text("Your plan. Organized.", color = TextSecondary, fontSize = 14.sp)
        Spacer(Modifier.height(20.dp))

        // Day strip — tap any day to preview it in the hero card below; it never navigates by itself.
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            dayNames.indices.forEach { index ->
                val day = index + 1
                val isSelected = day == selectedDay
                val isToday = day == today
                val shape = RoundedCornerShape(16.dp)
                Column(
                    Modifier
                        .width(56.dp)
                        .clip(shape)
                        .background(if (isSelected) NeonLime else SurfaceAlt, shape)
                        .border(1.dp, if (isToday && !isSelected) NeonLime else Color.Transparent, shape)
                        .clickable { selectedDay = day }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        dayNames[index].take(3).uppercase(),
                        color = if (isSelected) OnLime else TextSecondary,
                        fontSize = 10.sp, fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        weekDates[index].toString(),
                        color = if (isSelected) OnLime else TextPrimary,
                        fontSize = 17.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))

        // Hero — 2x1, the one clear focal tile.
        Column(
            Modifier.fillMaxWidth().premiumCard(24.dp).clickable { onOpenDay(selectedDay) }.padding(22.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (selectedDay == today) "Today's workout" else "${dayNames[selectedDay - 1]}'s plan",
                        color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        if (selectedDay == today) dateLabel else "Day $selectedDay of your weekly plan",
                        color = TextSecondary, fontSize = 11.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (selectedSplit.isBlank()) "No workout saved" else selectedSplit,
                        color = TextPrimary, fontSize = 27.sp, lineHeight = 31.sp,
                        fontWeight = FontWeight.Black, letterSpacing = (-0.7).sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (hasSelectedWorkout) {
                            BentoChip("${exercises.size} exercises")
                            BentoChip("${exercises.sumOf { it.sets }} sets")
                        } else {
                            BentoChip(if (selectedSplit.isBlank()) "Not planned" else "Rest day")
                        }
                    }
                }
                Box(
                    Modifier.size(42.dp).clip(CircleShape).background(NeonLime.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Open workout", tint = NeonLime)
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        // Tomorrow + Completed — two 1x1 stat tiles.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(Modifier.weight(1f).premiumCard(20.dp).padding(18.dp)) {
                Text("TOMORROW", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
                Spacer(Modifier.height(10.dp))
                Text(
                    if (tomorrowIsRest) "Rest" else tomorrowSplit,
                    color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Black,
                    maxLines = 2, lineHeight = 22.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (tomorrowIsRest) "Recovery day" else "$tomorrowCount exercises",
                    color = TextSecondary, fontSize = 12.sp
                )
            }
            Column(Modifier.weight(1f).premiumCard(20.dp).padding(18.dp)) {
                Text("COMPLETED", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
                Spacer(Modifier.height(10.dp))
                Text("$completed/${exercises.size}", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { pct },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = NeonLime, trackColor = SurfaceAlt
                )
            }
        }
        Spacer(Modifier.height(14.dp))

        // Exercise preview — 2x1.
        Column(Modifier.fillMaxWidth().premiumCard(22.dp).clickable { onOpenDay(selectedDay) }.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Exercises", Modifier.weight(1f), color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Text("View all", color = NeonLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            if (exercises.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                exercises.take(4).forEach { exercise ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(6.dp).background(NeonLime, CircleShape))
                        Spacer(Modifier.width(10.dp))
                        Text(exercise.name, Modifier.weight(1f), color = TextPrimary, fontSize = 13.sp, maxLines = 1)
                        Text("${exercise.sets} × ${exercise.reps}", color = TextSecondary, fontSize = 12.sp)
                    }
                }
                if (exercises.size > 4) {
                    Spacer(Modifier.height(2.dp))
                    Text("+ ${exercises.size - 4} more", color = NeonLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Spacer(Modifier.height(8.dp))
                Text(
                    if (selectedSplit.startsWith("Rest", ignoreCase = true)) "Take it easy — recovery is scheduled today."
                    else "Import a plan to see this day's workout here.",
                    color = TextSecondary, fontSize = 13.sp, lineHeight = 19.sp
                )
            }
        }
        Spacer(Modifier.height(14.dp))

        // Quick actions — two 1x1 tiles.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(Modifier.weight(1f).premiumCard(18.dp).clickable(onClick = onImportPlan).padding(16.dp)) {
                Icon(Icons.Default.UploadFile, contentDescription = null, tint = NeonLime)
                Spacer(Modifier.height(8.dp))
                Text("Import plan", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("Paste from any AI", color = TextSecondary, fontSize = 11.sp)
            }
            Column(Modifier.weight(1f).premiumCard(18.dp).clickable(onClick = onNutrition).padding(16.dp)) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = NeonLime)
                Spacer(Modifier.height(8.dp))
                Text("Nutrition", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("Shopping list", color = TextSecondary, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun BentoChip(text: String) {
    Box(
        Modifier.clip(CircleShape).background(NeonLime.copy(alpha = 0.14f)).padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text, color = NeonLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
