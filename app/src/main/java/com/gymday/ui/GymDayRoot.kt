package com.gymday.ui

import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.gif.AnimatedImageDecoder
import coil3.ImageLoader
import com.gymday.data.ExerciseEntity
import com.gymday.navigation.*
import com.gymday.settings.ReminderSettings
import kotlinx.serialization.Serializable

private val Ink = Color(0xFF242424)
private val Paper = Color(0xFFFAF7EF)
private val Mint = Color(0xFFC9E9D8)
private val Lavender = Color(0xFFE2D9F4)
private val Peach = Color(0xFFF6D8C8)

@Composable
fun GymDayRoot() {
    val nav = rememberNavController()
    val activity = LocalContext.current
    val startDay = remember {
        activity.getIntentDay()
    }
    MaterialTheme(colorScheme = lightColorScheme(background = Paper, surface = Paper, primary = Ink)) {
        NavHost(navController = nav, startDestination = if (startDay != null) "workout/$startDay" else "home") {
            composable("home") { HomeScreen(onOpen = { nav.navigate("workout/$it") }, onSettings = { nav.navigate("settings") }) }
            composable("workout/{day}", arguments = listOf(navArgument("day") { type = NavType.IntType })) {
                WorkoutScreen(day = it.arguments?.getInt("day") ?: 1, onBack = { nav.popBackStack() })
            }
            composable("settings") { SettingsScreen(onBack = { nav.popBackStack() }) }
        }
    }
}

private fun android.content.Context.getIntentDay(): Int? {
    val uri = (this as? android.app.Activity)?.intent?.data ?: return null
    return uri.lastPathSegment?.toIntOrNull()?.takeIf { it in 1..7 }
}

@Composable
private fun HomeScreen(onOpen: (Int) -> Unit, onSettings: () -> Unit) {
    val names = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    Column(Modifier.fillMaxSize().background(Paper).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("GYMDAY", fontWeight = FontWeight.Black, fontSize = 28.sp, color = Ink)
                Text("Your week, one rep at a time.", color = Ink.copy(alpha = .65f))
            }
            IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, "Settings", tint = Ink) }
        }
        Spacer(Modifier.height(20.dp))
        Text("WEEKLY SPLIT", fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(names.indices.toList()) { index ->
                val tint = listOf(Mint, Lavender, Peach)[index % 3]
                Row(
                    Modifier.fillMaxWidth().border(2.dp, Ink, RoundedCornerShape(18.dp))
                        .background(tint, RoundedCornerShape(18.dp)).clickable { onOpen(index + 1) }
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(names[index], color = Ink, fontWeight = FontWeight.Bold)
                        Text("Tap to plan your workout", color = Ink.copy(alpha = .7f), fontSize = 13.sp)
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = Ink)
                }
            }
        }
    }
}

@Composable
private fun WorkoutScreen(day: Int, onBack: () -> Unit, vm: WorkoutViewModel = hiltViewModel()) {
    val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    val exercises by vm.exercises.collectAsState()
    val workout by vm.workout.collectAsState()
    var split by remember(workout) { mutableStateOf(workout?.splitName ?: "") }
    var showAdd by remember { mutableStateOf(false) }
    LaunchedEffect(day) { vm.selectDay(day) }
    Column(Modifier.fillMaxSize().background(Paper).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = Ink) }
            Column {
                Text(days[day - 1].uppercase(), fontWeight = FontWeight.Black, fontSize = 22.sp, color = Ink)
                Text("TRAINING LOG", color = Ink.copy(alpha = .6f), fontSize = 11.sp)
            }
        }
        OutlinedTextField(value = split, onValueChange = { split = it }, label = { Text("Workout split name") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = { vm.saveSplit(split) }, modifier = Modifier.padding(top = 6.dp)) { Text("Save split") }
        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("EXERCISES", Modifier.weight(1f), fontWeight = FontWeight.Bold, color = Ink)
            Button(onClick = { showAdd = true }) { Icon(Icons.Default.Add, null); Text(" Add") }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(exercises, key = { it.id }) { item -> ExerciseCard(item, vm) }
        }
    }
    if (showAdd) AddExerciseDialog(onDismiss = { showAdd = false }, onSave = { n, s, r, w, notes -> vm.add(n, s, r, w, notes, null); showAdd = false })
}

@Composable
private fun ExerciseCard(item: ExerciseEntity, vm: WorkoutViewModel) {
    var expanded by remember { mutableStateOf(false) }
    val bg = if (item.isCompleted) Mint else Color.White
    Column(Modifier.fillMaxWidth().border(2.dp, Ink, RoundedCornerShape(18.dp)).background(bg, RoundedCornerShape(18.dp)).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = item.isCompleted, onCheckedChange = { vm.toggle(item) })
            Column(Modifier.weight(1f)) {
                Text(item.name, fontWeight = FontWeight.Bold, color = Ink)
                Text("${item.sets} sets  •  ${item.reps} reps  •  ${item.weight.ifBlank { "Bodyweight" }}", color = Ink.copy(alpha = .7f), fontSize = 13.sp)
            }
            IconButton(onClick = { expanded = !expanded }) { Icon(Icons.Default.ExpandMore, "Details", tint = Ink) }
            IconButton(onClick = { vm.delete(item.id) }) { Icon(Icons.Default.DeleteOutline, "Delete", tint = Ink) }
        }
        if (item.notes.isNotBlank()) Text(item.notes, color = Ink.copy(alpha = .8f), modifier = Modifier.padding(start = 48.dp))
        if (expanded) Text("Exercise details can be edited by adding a replacement entry in this starter build.", color = Ink, fontSize = 12.sp)
    }
}

@Composable
private fun AddExerciseDialog(onDismiss: () -> Unit, onSave: (String, Int, String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var sets by remember { mutableStateOf("3") }
    var reps by remember { mutableStateOf("8-12") }
    var weight by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Add exercise") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Exercise name") })
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(sets, { sets = it }, label = { Text("Sets") }, modifier = Modifier.weight(1f))
                OutlinedTextField(reps, { reps = it }, label = { Text("Reps") }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(weight, { weight = it }, label = { Text("Weight") })
            OutlinedTextField(notes, { notes = it }, label = { Text("Notes / form cues") })
        }
    }, confirmButton = { TextButton(onClick = { if (name.isNotBlank()) onSave(name.trim(), sets.toIntOrNull() ?: 3, reps, weight, notes) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
private fun SettingsScreen(onBack: () -> Unit, vm: SettingsViewModel = hiltViewModel()) {
    val reminder by vm.reminder.collectAsState()
    var hour by remember(reminder) { mutableStateOf(reminder.hour.toString()) }
    var minute by remember(reminder) { mutableStateOf(reminder.minute.toString().padStart(2, '0')) }
    Column(Modifier.fillMaxSize().background(Paper).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
            Text("Settings", fontWeight = FontWeight.Bold, fontSize = 24.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Daily workout reminder", Modifier.weight(1f))
            Switch(checked = reminder.enabled, onCheckedChange = { vm.save(reminder.copy(enabled = it)) })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(hour, { hour = it.take(2) }, label = { Text("Hour (0-23)") }, modifier = Modifier.weight(1f))
            OutlinedTextField(minute, { minute = it.take(2) }, label = { Text("Minute") }, modifier = Modifier.weight(1f))
        }
        Button(onClick = { vm.save(ReminderSettings(reminder.enabled, hour.toIntOrNull()?.coerceIn(0,23) ?: 18, minute.toIntOrNull()?.coerceIn(0,59) ?: 0)) }) { Text("Save reminder time") }
    }
}
