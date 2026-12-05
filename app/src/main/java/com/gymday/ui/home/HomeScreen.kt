package com.gymday.ui.home

import androidx.compose.foundation.background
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
    LaunchedEffect(today) { vm.selectDay(today) }
    val workouts by vm.allWorkouts.collectAsState()
    val exercises by vm.exercises.collectAsState()
    val todaySplit = workouts.find { it.dayOfWeek == today }?.splitName.orEmpty()
    val completed = exercises.count { it.isCompleted }
    val dateLabel = remember { SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()) }
    val hasTodayWorkout = todaySplit.isNotBlank() && !todaySplit.startsWith("Rest", ignoreCase = true)
    val progress = if (exercises.isEmpty()) 0f else completed.toFloat() / exercises.size

    Column(
        Modifier.fillMaxSize().background(Background).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("GYMDAY", color = NeonLime, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("Your training", color = TextPrimary, fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
                Text(dateLabel, color = TextSecondary, fontSize = 13.sp)
            }
            Box(
                Modifier.size(46.dp).premiumCard(16.dp).clickable(onClick = onSettings),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.Settings, contentDescription = "Settings", tint = TextPrimary) }
        }

        Column(Modifier.fillMaxWidth().premiumCard(24.dp).clickable { onOpenDay(today) }.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("TODAY'S WORKOUT", Modifier.weight(1f), color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("DAY $today", color = NeonLime, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(14.dp))
            Text(
                when {
                    todaySplit.isBlank() -> "No workout planned"
                    else -> todaySplit
                },
                color = TextPrimary, fontSize = 27.sp, lineHeight = 32.sp,
                fontWeight = FontWeight.Bold, letterSpacing = (-0.7).sp
            )
            Spacer(Modifier.height(5.dp))
            Text(
                when {
                    hasTodayWorkout -> "${exercises.size} exercises · $completed completed"
                    todaySplit.startsWith("Rest", ignoreCase = true) -> "Recovery day"
                    else -> "Add a plan to get your week organized"
                },
                color = TextSecondary, fontSize = 13.sp
            )
            if (exercises.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(SurfaceAlt)) {
                    Box(Modifier.fillMaxWidth(progress).fillMaxHeight().clip(CircleShape).background(NeonLime))
                }
                Spacer(Modifier.height(12.dp))
                exercises.take(3).forEach { exercise ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(if (exercise.isCompleted) NeonLime else Border))
                        Spacer(Modifier.width(10.dp))
                        Text(exercise.name, Modifier.weight(1f), color = TextPrimary, fontSize = 13.sp, maxLines = 1)
                        Text("${exercise.sets} × ${exercise.reps}", color = TextSecondary, fontSize = 12.sp)
                    }
                }
                if (exercises.size > 3) {
                    Text("+ ${exercises.size - 3} more", color = NeonLime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Spacer(Modifier.height(16.dp))
                Text(
                    if (todaySplit.startsWith("Rest", ignoreCase = true)) "Take it easy. Recovery is part of the plan."
                    else "Your saved exercises will appear here.",
                    color = TextSecondary, fontSize = 13.sp, lineHeight = 19.sp
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Open workout", Modifier.weight(1f), color = NeonLime, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.ChevronRight, null, tint = NeonLime)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Your week", Modifier.weight(1f), color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text("7 days", color = TextSecondary, fontSize = 12.sp)
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            dayNames.indices.forEach { index ->
                val day = index + 1
                val split = workouts.find { it.dayOfWeek == day }?.splitName.orEmpty()
                val isToday = day == today
                val hasWorkout = split.isNotBlank() && !split.startsWith("Rest", ignoreCase = true)
                Column(
                    Modifier.width(88.dp).premiumCard(18.dp)
                        .then(if (isToday) Modifier.background(NeonLime.copy(alpha = 0.09f), RoundedCornerShape(18.dp)) else Modifier)
                        .clickable { onOpenDay(day) }.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(dayNames[index].take(3).uppercase(), color = if (isToday) NeonLime else TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(weekDates[index].toString(), color = TextPrimary, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text(
                        when {
                            split.isBlank() -> "Not set"
                            split.startsWith("Rest", ignoreCase = true) -> "Rest"
                            else -> split
                        },
                        color = if (hasWorkout) TextPrimary else TextSecondary,
                        fontSize = 11.sp, fontWeight = if (hasWorkout) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 2, minLines = 2, lineHeight = 14.sp
                    )
                    Box(Modifier.size(6.dp).clip(CircleShape).background(if (hasWorkout) NeonLime else Border))
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(
                Modifier.weight(1f).premiumCard(20.dp).clickable(onClick = onImportPlan).padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Default.UploadFile, null, tint = NeonLime)
                Text("Import plan", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text("Paste an AI-generated workout", color = TextSecondary, fontSize = 11.sp, lineHeight = 15.sp)
            }
            Column(
                Modifier.weight(1f).premiumCard(20.dp).clickable(onClick = onNutrition).padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Default.ShoppingCart, null, tint = NeonLime)
                Text("Nutrition", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text("Food and shopping list", color = TextSecondary, fontSize = 11.sp, lineHeight = 15.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
