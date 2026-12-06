package com.gymday.ui.workout

import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.gymday.data.ExerciseEntity
import com.gymday.ui.WorkoutViewModel
import com.gymday.ui.common.MediaFullscreenDialog
import com.gymday.ui.common.isVideoPath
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
    var fullscreenMedia by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(day) { vm.selectDay(day) }
    val completed = exercises.count { it.isCompleted }

    Column(
        Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = TextPrimary) }
            Column(Modifier.weight(1f)) {
                Text("WORKOUT PLAN", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text(dayNames[day - 1], fontWeight = FontWeight.Bold, fontSize = 25.sp, color = TextPrimary)
            }
            Box(Modifier.clip(CircleShape).background(SurfaceAlt).padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text("DAY $day", color = NeonLime, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().premiumCard(20.dp).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("SESSION PROGRESS", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(6.dp))
                Text("$completed / ${exercises.size} completed", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { if (exercises.isEmpty()) 0f else completed.toFloat() / exercises.size },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    color = NeonLime, trackColor = SurfaceAlt
                )
            }
            Spacer(Modifier.width(16.dp))
            Text(if (exercises.isEmpty()) "—" else "${(completed * 100 / exercises.size)}%", color = NeonLime, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }
        Spacer(Modifier.height(14.dp))
        Column(Modifier.fillMaxWidth().premiumCard(20.dp).padding(16.dp)) {
            Text("WORKOUT NAME", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = split, onValueChange = { split = it },
                placeholder = { Text("e.g. Push day") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                    focusedBorderColor = NeonLime, unfocusedBorderColor = Border
                )
            )
            Spacer(Modifier.height(10.dp))
            AccentButton("Save workout name", { vm.saveSplit(split) }, Modifier.fillMaxWidth())
        }
        Row(Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Exercises", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("${exercises.size} in this session · hold the handle to reorder", color = TextSecondary, fontSize = 12.sp)
            }
            FilledTonalButton(onClick = { showAdd = true }, colors = ButtonDefaults.filledTonalButtonColors(containerColor = NeonLime, contentColor = OnLime)) {
                Icon(Icons.Default.Add, null)
                Spacer(Modifier.width(5.dp))
                Text("Add exercise")
            }
        }
        if (exercises.isEmpty()) {
            Column(Modifier.fillMaxWidth().premiumCard(18.dp).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.FitnessCenter, null, tint = TextSecondary, modifier = Modifier.size(30.dp))
                Spacer(Modifier.height(8.dp))
                Text("No exercises yet", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Text("Add your first exercise to build this session.", color = TextSecondary, fontSize = 12.sp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                itemsIndexed(exercises, key = { _, item -> item.id }) { index, item ->
                    ExerciseCard(
                        item = item,
                        vm = vm,
                        canMoveUp = index > 0,
                        canMoveDown = index < exercises.lastIndex,
                        onMoveUp = {
                            val ids = exercises.map { it.id }.toMutableList()
                            val moved = ids.removeAt(index)
                            ids.add(index - 1, moved)
                            vm.reorder(ids)
                        },
                        onMoveDown = {
                            val ids = exercises.map { it.id }.toMutableList()
                            val moved = ids.removeAt(index)
                            ids.add(index + 1, moved)
                            vm.reorder(ids)
                        },
                        onOpenMedia = { path -> fullscreenMedia = path }
                    )
                }
            }
        }
    }
    if (showAdd) AddExerciseDialog(
        vm = vm,
        onDismiss = { showAdd = false },
        onSave = { n, s, r, w, notes, media, steps, muscles -> vm.add(n, s, r, w, notes, media, steps, muscles); showAdd = false }
    )
    fullscreenMedia?.let { path -> MediaFullscreenDialog(path) { fullscreenMedia = null } }
}

@Composable
private fun ExerciseCard(
    item: ExerciseEntity,
    vm: WorkoutViewModel,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onOpenMedia: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var showEdit by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().premiumCard(18.dp).padding(13.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column {
                IconButton(onClick = onMoveUp, enabled = canMoveUp, modifier = Modifier.size(22.dp)) {
                    Icon(Icons.Default.KeyboardArrowUp, "Move up", tint = if (canMoveUp) TextSecondary else Border, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onMoveDown, enabled = canMoveDown, modifier = Modifier.size(22.dp)) {
                    Icon(Icons.Default.KeyboardArrowDown, "Move down", tint = if (canMoveDown) TextSecondary else Border, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = item.mediaPath != null) { item.mediaPath?.let(onOpenMedia) }
            ) {
                if (item.mediaPath != null) {
                    AsyncImage(
                        model = File(item.mediaPath), contentDescription = item.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    if (isVideoPath(item.mediaPath)) {
                        Box(
                            Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                    }
                } else {
                    Box(Modifier.fillMaxSize().background(SurfaceAlt), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.FitnessCenter, null, tint = TextSecondary)
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.name, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 15.sp)
                Spacer(Modifier.height(3.dp))
                Text("${item.sets} sets  ·  ${item.reps} reps", color = TextSecondary, fontSize = 12.sp)
                Text(item.weight.ifBlank { "Bodyweight" }, color = NeonLime, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            Checkbox(
                checked = item.isCompleted, onCheckedChange = { vm.toggle(item) },
                colors = CheckboxDefaults.colors(checkedColor = NeonLime, checkmarkColor = OnLime)
            )
            IconButton(onClick = { showEdit = true }) { Icon(Icons.Default.Edit, "Edit exercise", tint = TextSecondary) }
            IconButton(onClick = { expanded = !expanded }) { Icon(Icons.Default.ExpandMore, "Details", tint = TextSecondary) }
        }
        if (expanded) {
            HorizontalDivider(color = Border, modifier = Modifier.padding(vertical = 10.dp))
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
            TextButton(onClick = { vm.delete(item.id) }, modifier = Modifier.align(Alignment.End)) {
                Icon(Icons.Default.DeleteOutline, null)
                Spacer(Modifier.width(4.dp))
                Text("Delete exercise")
            }
        }
    }
    if (showEdit) {
        EditExerciseDialog(
            vm = vm,
            item = item,
            onDismiss = { showEdit = false },
            onSave = { updated -> vm.update(updated); showEdit = false }
        )
    }
}

/** Reads a single pasted image/video [Uri] off the system clipboard, if one is there. */
private fun pastedMediaUri(context: Context): Uri? {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    val clip = clipboard.primaryClip ?: return null
    if (clip.itemCount == 0) return null
    return clip.getItemAt(0).uri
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
    var pasteMsg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) scope.launch { mediaPath = vm.importMedia(uri) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add exercise") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(name, { name = it }, label = { Text("Exercise name") })
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(sets, { sets = it }, label = { Text("Sets") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(reps, { reps = it }, label = { Text("Reps") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(weight, { weight = it }, label = { Text("Weight") })
                OutlinedTextField(muscles, { muscles = it }, label = { Text("Target muscles (optional)") })
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes / form cues") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)) }) {
                        Icon(Icons.Default.AddAPhoto, null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (mediaPath == null) "Add photo/video" else "Demo attached ✓")
                    }
                    OutlinedButton(onClick = {
                        val uri = pastedMediaUri(context)
                        if (uri != null) scope.launch { mediaPath = vm.importMedia(uri) } else pasteMsg = "No image or video on the clipboard."
                    }) {
                        Icon(Icons.Default.ContentPaste, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Paste")
                    }
                }
                pasteMsg?.let { Text(it, color = TextSecondary, fontSize = 12.sp) }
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

/** Lets you change every field of an existing exercise, including swapping or removing its demo photo/GIF/video. */
@Composable
private fun EditExerciseDialog(
    vm: WorkoutViewModel,
    item: ExerciseEntity,
    onDismiss: () -> Unit,
    onSave: (ExerciseEntity) -> Unit
) {
    var name by remember { mutableStateOf(item.name) }
    var sets by remember { mutableStateOf(item.sets.toString()) }
    var reps by remember { mutableStateOf(item.reps) }
    var weight by remember { mutableStateOf(item.weight) }
    var notes by remember { mutableStateOf(item.notes) }
    var muscles by remember { mutableStateOf(item.targetMuscles) }
    var mediaPath by remember { mutableStateOf(item.mediaPath) }
    var pasteMsg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) scope.launch { mediaPath = vm.importMedia(uri) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit exercise") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(name, { name = it }, label = { Text("Exercise name") })
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(sets, { sets = it }, label = { Text("Sets") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(reps, { reps = it }, label = { Text("Reps") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(weight, { weight = it }, label = { Text("Weight") })
                OutlinedTextField(muscles, { muscles = it }, label = { Text("Target muscles (optional)") })
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes / form cues") })

                val currentMedia = mediaPath
                if (currentMedia != null) {
                    AsyncImage(
                        model = File(currentMedia), contentDescription = name,
                        modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)) }) {
                        Icon(Icons.Default.AddAPhoto, null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (currentMedia == null) "Add photo/video" else "Change")
                    }
                    OutlinedButton(onClick = {
                        val uri = pastedMediaUri(context)
                        if (uri != null) scope.launch { mediaPath = vm.importMedia(uri) } else pasteMsg = "No image or video on the clipboard."
                    }) {
                        Icon(Icons.Default.ContentPaste, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Paste")
                    }
                    if (currentMedia != null) {
                        TextButton(onClick = { mediaPath = null }) { Text("Remove") }
                    }
                }
                pasteMsg?.let { Text(it, color = TextSecondary, fontSize = 12.sp) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank()) {
                    onSave(
                        item.copy(
                            name = name.trim(),
                            sets = sets.toIntOrNull() ?: item.sets,
                            reps = reps,
                            weight = weight,
                            notes = notes,
                            targetMuscles = muscles,
                            mediaPath = mediaPath
                        )
                    )
                }
            }) { Text("Save changes") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
