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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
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

@Composable
fun HomeScreen(
    onOpenDay: (Int) -> Unit,
    onNutrition: () -> Unit,
    onImportPlan: () -> Unit,
    onSettings: () -> Unit,
    vm: WorkoutViewModel = hiltViewModel()
) {
    val dayNames = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    val today = remember {
        val cal = Calendar.getInstance()
        ((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1
    }
    val weekDates = remember {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7))
        List(7) { i ->
            val date = cal.clone() as Calendar
            date.add(Calendar.DAY_OF_YEAR, i)
            date.get(Calendar.DAY_OF_MONTH)
        }
    }

    // The day currently previewed in the "Workout of the Day" card. Starts on today,
    // but tapping any day in the weekly strip below re-points this at that day instead
    // of immediately navigating away, so the card always shows what's selected.
    var selectedDay by remember { mutableStateOf(today) }

    LaunchedEffect(selectedDay) { vm.selectDay(selectedDay) }
    val workouts by vm.allWorkouts.collectAsState()
    val exercises by vm.exercises.collectAsState()
    val selectedSplit = workouts.find { it.dayOfWeek == selectedDay }?.splitName.orEmpty()
    val completed = exercises.count { it.isCompleted }
    val dateLabel = remember {
        SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
    }
    val hasSelectedWorkout = selectedSplit.isNotBlank() && !selectedSplit.startsWith("Rest", ignoreCase = true)

    Column(
        Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        // Brand header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Text("Gym", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 34.sp, letterSpacing = (-1.5).sp)
                Text("Day", color = NeonLime, fontWeight = FontWeight.Black, fontSize = 34.sp, letterSpacing = (-1.5).sp)
            }
            Box(
                Modifier
                    .size(46.dp)
                    .premiumCard(16.dp)
                    .clickable(onClick = onSettings),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = TextPrimary)
            }
        }
        Text("Your plan. Organized.", color = TextSecondary, fontSize = 14.sp)
        Spacer(Modifier.height(22.dp))

        // Main workflow: import a plan generated in any AI app.
        Row(
            Modifier
                .fillMaxWidth()
                .premiumCard(22.dp)
                .clickable(onClick = onImportPlan)
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NeonLime.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null, tint = NeonLime)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Import workout plan", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(3.dp))
                Text("Paste a plan from ChatGPT, Gemini or any AI", color = TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
            }
            Spacer(Modifier.width(8.dp))
            Text("Paste", color = NeonLime, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = NeonLime)
        }

        Spacer(Modifier.height(28.dp))

        // Previewed day comes directly from the saved weekly plan — tap a day below to change it.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (selectedDay == today) "Workout of the Day" else "${dayNames[selectedDay - 1]}'s Plan",
                    color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp
                )
                Text(
                    if (selectedDay == today) dateLabel else "Previewing day $selectedDay of your weekly plan",
                    color = TextSecondary, fontSize = 13.sp
                )
            }
            Box(
                Modifier
                    .clip(CircleShape)
                    .background(SurfaceAlt)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    if (selectedDay == today) "TODAY" else "DAY $selectedDay",
                    color = NeonLime, fontSize = 11.sp, fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        Column(
            Modifier
                .fillMaxWidth()
                .premiumCard(24.dp)
                .clickable { onOpenDay(selectedDay) }
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (selectedSplit.isBlank()) "No workout saved" else selectedSplit,
                        color = TextPrimary,
                        fontSize = 27.sp,
                        lineHeight = 31.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.7).sp
                    )
                    Spacer(Modifier.height(7.dp))
                    Text(
                        when {
                            hasSelectedWorkout -> "${exercises.size} exercises"
                            selectedSplit.startsWith("Rest", ignoreCase = true) -> "Recovery day"
                            else -> "Import a plan to see this day's workout"
                        },
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
                Box(
                    Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(NeonLime.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "View workout", tint = NeonLime)
                }
            }

            if (exercises.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                exercises.take(3).forEachIndexed { index, exercise ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(6.dp).background(NeonLime, CircleShape)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            exercise.name,
                            Modifier.weight(1f),
                            color = TextPrimary,
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                        Text(
                            "${exercise.sets} × ${exercise.reps}",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                if (exercises.size > 3) {
                    Text("+ ${exercises.size - 3} more exercises", color = NeonLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "$completed of ${exercises.size} completed  ·  View workout",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            } else {
                Spacer(Modifier.height(14.dp))
                Text(
                    if (selectedSplit.startsWith("Rest", ignoreCase = true)) "Take it easy. Your plan has scheduled recovery this day."
                    else "Your saved plan will appear here, organized by day.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        // Tap a day to preview it above; the strip itself never navigates.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Your weekly plan", Modifier.weight(1f), color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            Text("7 days", color = TextSecondary, fontSize = 12.sp)
        }
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            dayNames.indices.forEach { index ->
                val day = index + 1
                val split = workouts.find { it.dayOfWeek == day }?.splitName.orEmpty()
                val isSelected = day == selectedDay
                val isToday = day == today
                val hasWorkout = split.isNotBlank() && !split.startsWith("Rest", ignoreCase = true)
                val shape = RoundedCornerShape(17.dp)
                Column(
                    Modifier
                        .width(92.dp)
                        .clip(shape)
                        .background(if (isSelected) AccentBrush else CardBrush, shape)
                        .border(1.dp, if (isSelected || isToday) NeonLime else Border, shape)
                        .clickable { selectedDay = day }
                        .padding(horizontal = 10.dp, vertical = 13.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(dayNames[index].take(3).uppercase(), color = if (isSelected) MaterialTheme.colorScheme.onPrimary else TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        if (isToday) {
                            Spacer(Modifier.width(4.dp))
                            Box(Modifier.size(4.dp).background(if (isSelected) MaterialTheme.colorScheme.onPrimary else NeonLime, CircleShape))
                        }
                    }
                    Spacer(Modifier.height(7.dp))
                    Text(weekDates[index].toString(), color = if (isSelected) MaterialTheme.colorScheme.onPrimary else TextPrimary, fontSize = 23.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.height(9.dp))
                    Text(
                        when {
                            split.isBlank() -> "Not set"
                            split.startsWith("Rest", ignoreCase = true) -> "Rest"
                            else -> split
                        },
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else if (hasWorkout) TextPrimary else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected || hasWorkout) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 2,
                        minLines = 2,
                        lineHeight = 13.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier
                            .size(5.dp)
                            .background(if (hasWorkout || isSelected) (if (isSelected) MaterialTheme.colorScheme.onPrimary else NeonLime) else Border, CircleShape)
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .premiumCard(18.dp)
                .clickable(onClick = onNutrition)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = NeonLime)
            Spacer(Modifier.width(12.dp))
            Text("Nutrition & shopping list", Modifier.weight(1f), color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
        }
        Spacer(Modifier.height(18.dp))
    }
}
