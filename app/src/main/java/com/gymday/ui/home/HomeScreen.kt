package com.gymday.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
    // Day-of-month numbers for Mon..Sun of the current week
    val weekDates = remember {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7))
        List(7) { i ->
            val c = cal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, i)
            c.get(Calendar.DAY_OF_MONTH)
        }
    }
    LaunchedEffect(Unit) { vm.selectDay(today) }
    val workouts by vm.allWorkouts.collectAsState()
    val exercises by vm.exercises.collectAsState()
    val todaySplit = workouts.find { it.dayOfWeek == today }?.splitName ?: "—"
    val completed = exercises.count { it.isCompleted }
    val dateLabel = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date()) }
    val progress = if (exercises.isEmpty()) 0f else completed.toFloat() / exercises.size

    Column(
        Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(dayNames[today - 1], fontWeight = FontWeight.Black, fontSize = 38.sp, letterSpacing = (-1).sp, color = TextPrimary)
                Text(dateLabel, color = TextSecondary, fontSize = 14.sp)
            }
            Box(
                Modifier
                    .size(46.dp)
                    .premiumCard(16.dp)
                    .clickable(onClick = onSettings),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.Settings, "Settings", tint = TextPrimary) }
        }
        Spacer(Modifier.height(22.dp))

        // Hero card
        Box(
            Modifier
                .fillMaxWidth()
                .premiumCard(28.dp)
                .clickable { onOpenDay(today) }
        ) {
            Box(
                Modifier
                    .size(220.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 70.dp, y = (-70).dp)
                    .background(
                        Brush.radialGradient(listOf(NeonLime.copy(alpha = 0.28f), Color.Transparent)),
                        CircleShape
                    )
            )
            Column(Modifier.padding(22.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("TODAY'S WORKOUT", color = NeonLime, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.4.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(todaySplit, color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 28.sp, letterSpacing = (-0.5).sp)
                        Text("${exercises.size} exercises", color = TextSecondary, fontSize = 14.sp)
                    }
                    if (exercises.isNotEmpty()) {
                        ProgressRing(progress, "${(progress * 100).toInt()}%")
                    } else {
                        Icon(Icons.Default.ChevronRight, null, tint = TextSecondary)
                    }
                }
                Spacer(Modifier.height(18.dp))
                if (exercises.isNotEmpty()) {
                    Text("$completed of ${exercises.size} done", color = TextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(14.dp))
                    AccentButton(
                        text = "Start Workout",
                        onClick = { onOpenDay(today) },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.PlayArrow
                    )
                } else {
                    Text(
                        if (todaySplit.startsWith("Rest")) "Rest day — recover and hydrate." else "No exercises yet for this day.",
                        color = TextSecondary, fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickCard(Modifier.weight(1f), Icons.Default.ShoppingCart, "Nutrition", "Shop list", onNutrition)
            QuickCard(Modifier.weight(1f), Icons.Default.UploadFile, "Import Plan", "From text", onImportPlan)
        }

        Spacer(Modifier.height(26.dp))
        SectionLabel("Your plan")
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            dayNames.indices.forEach { idx ->
                val day = idx + 1
                val split = workouts.find { it.dayOfWeek == day }?.splitName ?: ""
                val isToday = day == today
                val hasWorkout = split.isNotBlank() && !split.startsWith("Rest")
                val shape = RoundedCornerShape(16.dp)
                Column(
                    Modifier
                        .weight(1f)
                        .clip(shape)
                        .background(if (isToday) AccentBrush else CardBrush, shape)
                        .border(1.dp, if (isToday) NeonLime else Border, shape)
                        .clickable { onOpenDay(day) }
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        dayNames[idx].take(3),
                        color = if (isToday) Color.Black else TextSecondary,
                        fontSize = 11.sp, fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        weekDates[idx].toString(),
                        color = if (isToday) Color.Black else TextPrimary,
                        fontSize = 17.sp, fontWeight = FontWeight.Black
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        Modifier
                            .size(5.dp)
                            .background(
                                when {
                                    isToday -> Color.Black
                                    hasWorkout -> NeonLime
                                    else -> Border
                                },
                                CircleShape
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressRing(progress: Float, label: String) {
    Box(Modifier.size(84.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 9.dp.toPx()
            val inset = stroke / 2
            val topLeft = Offset(inset, inset)
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(SurfaceAlt, 0f, 360f, false, topLeft = topLeft, size = arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            if (progress > 0f) {
                drawArc(NeonLime, -90f, 360f * progress, false, topLeft = topLeft, size = arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            }
        }
        Text(label, color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 18.sp)
    }
}

@Composable
private fun QuickCard(modifier: Modifier, icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Column(
        modifier
            .premiumCard(22.dp)
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Box(
            Modifier
                .size(40.dp)
                .background(NeonLime.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = NeonLime) }
        Spacer(Modifier.height(12.dp))
        Text(title, color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
        Text(subtitle, color = TextSecondary, fontSize = 12.sp)
    }
}
