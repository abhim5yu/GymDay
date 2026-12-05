package com.gymday.ui.workout

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.gymday.data.ExerciseEntity
import com.gymday.ui.WorkoutViewModel
import com.gymday.ui.theme.*
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun WorkoutScreen(day: Int, onBack: () -> Unit, vm: WorkoutViewModel = hiltViewModel()) {
    val dayNames = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    val exercises by vm.exercises.collectAsState()
    val workout by vm.workout.collectAsState()
    var split by remember(workout) { mutableStateOf(workout?.splitName ?: "") }
    var showAdd by remember { mutableStateOf(false) }
    LaunchedEffect(day) { vm.selectDay(day) }

    Column(Modifier.fillMaxSize().background(Background).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = TextPrimary) }
            Column {
                Text(dayNames[day - 1].uppercase(), fontWeight = FontWeight.Black, fontSize = 20.sp, color = TextPrimary)
                Text("TRAINING LOG", color = TextSecondary, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = split, onValueChange = { split = it },
            label = { Text("Workout split name") }, modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonLime
            )
        )
        Button(
            onClick = { vm.saveSplit(split) }, modifier = Modifier.padding(top = 8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = Color.Black)
        ) { Text("Save split") }
        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("EXERCISES", Modifier.weight(1f), fontWeight = FontWeight.Bold, color = TextPrimary)
            OutlinedButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, null); Text(" Add") }
        }
        if (exercises.isEmpty()) {
            Text("No exercises yet. Tap Add to build out this day.", color = TextSecondary, fontSize = 13.sp)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(exercises, key = { it.id }) { item -> ExerciseCard(item, vm) }
        }
    }
    if (showAdd) AddExerciseDialog(
        vm = vm,
        onDismiss = { showAdd = false },
        onSave = { n, s, r, w, notes, media, steps, muscles -> vm.add(n, s, r, w, notes, media, steps, muscles); showAdd = false }
    )
}

@Composable
private fun ExerciseCard(item: ExerciseEntity, vm: WorkoutViewModel) {
    var expanded by remember { mutableStateOf(false) }
    val bg = if (item.isCompleted) SurfaceAlt else Surface
    Column(
        Modifier
            .fillMaxWidth()
            .border(1.dp, if (item.isCompleted) NeonLime else Border, RoundedCornerShape(18.dp))
            .background(bg, RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (item.mediaPath != null) {
                AsyncImage(
                    model = File(item.mediaPath), contentDescription = item.name,
                    modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(SurfaceAlt),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.FitnessCenter, null, tint = TextSecondary) }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.name, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(
                    "${item.sets} sets  •  ${item.reps} reps  •  ${item.weight.ifBlank { "Bodyweight" }}",
                    color = TextSecondary, fontSize = 13.sp
                )
            }
            Checkbox(
                checked = item.isCompleted, onCheckedChange = { vm.toggle(item) },
                colors = CheckboxDefaults.colors(checkedColor = NeonLime, checkmarkColor = Color.Black)
            )
            IconButton(onClick = { expanded = !expanded }) { Icon(Icons.Default.ExpandMore, "Details", tint = TextSecondary) }
            IconButton(onClick = { vm.delete(item.id) }) { Icon(Icons.Default.DeleteOutline, "Delete", tint = TextSecondary) }
        }
        if (expanded) {
            Spacer(Modifier.height(10.dp))
            if (item.targetMuscles.isNotBlank()) {
                Text("TARGET MUSCLES", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(item.targetMuscles, color = TextPrimary, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
            }
            if (item.instructionSteps.isNotBlank()) {
                Text("INSTRUCTIONS", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                item.instructionSteps.split("|").forEachIndexed { i, step ->
                    Text("${i + 1}. $step", color = TextPrimary, fontSize = 13.sp)
                }
                Spacer(Modifier.height(8.dp))
            }
            if (item.notes.isNotBlank()) {
                Text("NOTES", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(item.notes, color = TextPrimary, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun AddExerciseDialog(
    vm: WorkoutViewModel,
    onDismiss: () -> Unit,
    onSave: (String, Int, String, String, String, String?, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var sets by remember { mutableStateOf("3") }
    var reps by remember { mutableStateOf("8-12") }
    var weight by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var muscles by remember { mutableStateOf("") }
    var mediaPath by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) scope.launch { mediaPath = vm.importMedia(uri) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add exercise") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Exercise name") })
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(sets, { sets = it }, label = { Text("Sets") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(reps, { reps = it }, label = { Text("Reps") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(weight, { weight = it }, label = { Text("Weight") })
                OutlinedTextField(muscles, { muscles = it }, label = { Text("Target muscles (optional)") })
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes / form cues") })
                OutlinedButton(onClick = { launcher.launch("image/*") }) {
                    Icon(Icons.Default.AddAPhoto, null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (mediaPath == null) "Add demo photo/GIF" else "Demo attached ✓")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank()) onSave(name.trim(), sets.toIntOrNull() ?: 3, reps, weight, notes, mediaPath, "", muscles)
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
