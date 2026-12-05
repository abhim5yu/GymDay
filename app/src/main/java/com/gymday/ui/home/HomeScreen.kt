package com.gymday.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
    LaunchedEffect(Unit) { vm.selectDay(today) }
    val workouts by vm.allWorkouts.collectAsState()
    val exercises by vm.exercises.collectAsState()
    val todaySplit = workouts.find { it.dayOfWeek == today }?.splitName ?: "—"
    val completed = exercises.count { it.isCompleted }
    val dateLabel = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date()) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(dayNames[today - 1], fontWeight = FontWeight.Black, fontSize = 28.sp, color = TextPrimary)
                Text(dateLabel, color = TextSecondary, fontSize = 13.sp)
            }
            IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, "Settings", tint = TextPrimary) }
        }
        Spacer(Modifier.height(20.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .border(1.dp, Border, RoundedCornerShape(20.dp))
                .background(Surface, RoundedCornerShape(20.dp))
                .clickable { onOpenDay(today) }
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FitnessCenter, null, tint = NeonLime)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Today's Workout", fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("$todaySplit  •  ${exercises.size} exercises", color = TextSecondary, fontSize = 13.sp)
                }
                Icon(Icons.Default.ChevronRight, null, tint = TextSecondary)
            }
            if (exercises.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Text(
                    "$completed / ${exercises.size}  •  ${completed * 100 / exercises.size}%",
                    color = NeonLime, fontWeight = FontWeight.Bold, fontSize = 13.sp
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { completed.toFloat() / exercises.size },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = NeonLime,
                    trackColor = SurfaceAlt
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { onOpenDay(today) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = Color.Black)
                ) {
                    Icon(Icons.Default.PlayArrow, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Start Workout", fontWeight = FontWeight.Bold)
                }
            } else {
                Spacer(Modifier.height(10.dp))
                Text(
                    if (todaySplit.startsWith("Rest")) "Rest day — recover and hydrate." else "No exercises yet for this day.",
                    color = TextSecondary, fontSize = 13.sp
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickCard(Modifier.weight(1f), Icons.Default.ShoppingCart, "Nutrition", "Shop list", onNutrition)
            QuickCard(Modifier.weight(1f), Icons.Default.UploadFile, "Import Plan", "From text", onImportPlan)
        }
        Spacer(Modifier.height(20.dp))
        Text("YOUR PLAN", fontWeight = FontWeight.Bold, color = TextSecondary, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(dayNames.indices.toList()) { idx ->
                val day = idx + 1
                val split = workouts.find { it.dayOfWeek == day }?.splitName ?: ""
                val isToday = day == today
                Column(
                    Modifier
                        .border(1.dp, if (isToday) NeonLime else Border, RoundedCornerShape(14.dp))
                        .background(if (isToday) NeonLime else Surface, RoundedCornerShape(14.dp))
                        .clickable { onOpenDay(day) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        dayNames[idx].take(3).uppercase(),
                        color = if (isToday) Color.Black else TextSecondary,
                        fontSize = 11.sp, fontWeight = FontWeight.Bold
                    )
                    Text(
                        split.ifBlank { "…" },
                        color = if (isToday) Color.Black else TextPrimary, fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickCard(modifier: Modifier, icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Column(
        modifier
            .border(1.dp, Border, RoundedCornerShape(16.dp))
            .background(Surface, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Icon(icon, null, tint = NeonLime)
        Spacer(Modifier.height(8.dp))
        Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(subtitle, color = TextSecondary, fontSize = 12.sp)
    }
}
