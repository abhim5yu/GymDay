package com.gymday.ui.workout

import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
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
    var adding by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ExerciseEntity?>(null) }
    var fullscreenMedia by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(day) { vm.selectDay(day) }
    val completed = exercises.count { it.isCompleted }

    // Hold-to-drag state. `order` is the on-screen order while a drag is in progress and is
    // written to the database once, when the finger lifts.
    var order by remember(exercises) { mutableStateOf(exercises) }
    var draggingId by remember { mutableStateOf<Long?>(null) }
    var dragOffset by remember { mutableStateOf(0f) }
    val listState = rememberLazyListState()
    val gapPx = with(LocalDensity.current) { 10.dp.toPx() }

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
                Text("${exercises.size} in this session · hold ⋮⋮ to reorder", color = TextSecondary, fontSize = 12.sp)
            }
            FilledTonalButton(onClick = { adding = true }, colors = ButtonDefaults.filledTonalButtonColors(containerColor = NeonLime, contentColor = OnLime)) {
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
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                itemsIndexed(order, key = { _, item -> item.id }) { _, item ->
                    val isDragging = draggingId == item.id
                    ExerciseCard(
                        item = item,
                        vm = vm,
                        modifier = Modifier
                            .animateItem()
                            .zIndex(if (isDragging) 1f else 0f)
                            .graphicsLayer { translationY = if (isDragging) dragOffset else 0f },
                        handleModifier = Modifier.pointerInput(item.id) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    draggingId = item.id
                                    dragOffset = 0f
                                },
                                onDrag = { change, amount ->
                                    change.consume()
                                    dragOffset += amount.y
                                    val id = draggingId
                                    val from = if (id == null) -1 else order.indexOfFirst { it.id == id }
                                    if (from >= 0) {
                                        val visible = listState.layoutInfo.visibleItemsInfo
                                        val below = order.getOrNull(from + 1)
                                        val above = order.getOrNull(from - 1)
                                        val belowH = below?.let { b -> visible.firstOrNull { it.key == b.id }?.size }?.let { it + gapPx }
                                        val aboveH = above?.let { a -> visible.firstOrNull { it.key == a.id }?.size }?.let { it + gapPx }
                                        if (belowH != null && dragOffset > belowH / 2f) {
                                            order = order.toMutableList().apply { add(from + 1, removeAt(from)) }
                                            dragOffset -= belowH
                                        } else if (aboveH != null && dragOffset < -aboveH / 2f) {
                                            order = order.toMutableList().apply { add(from - 1, removeAt(from)) }
                                            dragOffset += aboveH
                                        }
                                    }
                                },
                                onDragEnd = {
                                    vm.reorder(order.map { it.id })
                                    draggingId = null
                                    dragOffset = 0f
                                },
                                onDragCancel = {
                                    order = exercises
                                    draggingId = null
                                    dragOffset = 0f
                                }
                            )
                        },
                        onOpenMedia = { path -> fullscreenMedia = path },
                        onEdit = { editing = item }
                    )
                }
            }
        }
    }
    if (adding) ExerciseSheet(vm = vm, existing = null, onDismiss = { adding = false })
    editing?.let { current -> ExerciseSheet(vm = vm, existing = current, onDismiss = { editing = null }) }
    fullscreenMedia?.let { path -> MediaFullscreenDialog(path) { fullscreenMedia = null } }
}

@Composable
private fun ExerciseCard(
    item: ExerciseEntity,
    vm: WorkoutViewModel,
    modifier: Modifier,
    handleModifier: Modifier,
    onOpenMedia: (String) -> Unit,
    onEdit: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier.fillMaxWidth().premiumCard(18.dp).padding(13.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.DragHandle, "Hold to reorder", tint = TextSecondary,
                modifier = handleModifier.padding(end = 6.dp).size(24.dp)
            )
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
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Edit exercise", tint = TextSecondary) }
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
}

/** Reads a single pasted image/video [Uri] off the system clipboard, if one is there. */
private fun pastedMediaUri(context: Context): Uri? {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    val clip = clipboard.primaryClip ?: return null
    if (clip.itemCount == 0) return null
    return clip.getItemAt(0).uri
}

private fun parseKg(text: String?): Double =
    text?.filter { it.isDigit() || it == '.' }?.toDoubleOrNull() ?: 0.0

private fun formatKg(kg: Double): String =
    if (kg % 1.0 == 0.0) kg.toInt().toString() else String.format("%.1f", kg)

private fun stepReps(text: String, delta: Int): String {
    val current = text.takeWhile { it.isDigit() }.toIntOrNull() ?: 8
    return (current + delta).coerceAtLeast(1).toString()
}

/**
 * Add / edit exercise as a bottom sheet, styled with the app's tokens:
 * tinted name field, Sets/Reps steppers, Weight with quick chips, media + clipboard paste.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExerciseSheet(vm: WorkoutViewModel, existing: ExerciseEntity?, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var sets by remember { mutableStateOf(existing?.sets ?: 3) }
    var reps by remember { mutableStateOf(existing?.reps ?: "8") }
    var kg by remember { mutableStateOf(parseKg(existing?.weight)) }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var muscles by remember { mutableStateOf(existing?.targetMuscles ?: "") }
    var mediaPath by remember { mutableStateOf(existing?.mediaPath) }
    var message by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) scope.launch { mediaPath = vm.importMedia(uri) }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Background) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                if (existing == null) "New exercise" else "Edit exercise",
                color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold
            )

            // Name — tinted field, like the reference mockup but in the app's lime accent.
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(NeonLime.copy(alpha = 0.14f))
                    .padding(16.dp)
            ) {
                Text("EXERCISE NAME", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(4.dp))
                BasicTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    textStyle = TextStyle(color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold),
                    decorationBox = { inner ->
                        if (name.isEmpty()) Text("e.g. Pike Push-ups", color = TextSecondary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        inner()
                    }
                )
            }

            // Sets / Reps steppers.
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StepperTile(
                    label = "Sets", value = sets.toString(),
                    onMinus = { if (sets > 1) sets -= 1 },
                    onPlus = { sets += 1 },
                    modifier = Modifier.weight(1f)
                )
                StepperTile(
                    label = "Reps", value = reps,
                    onMinus = { reps = stepReps(reps, -1) },
                    onPlus = { reps = stepReps(reps, 1) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Weight with quick chips. 0 means bodyweight and is stored as an empty string.
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(SurfaceAlt).padding(16.dp)) {
                Text("WEIGHT (KG)", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(6.dp))
                Text(formatKg(kg), color = TextPrimary, fontSize = 32.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ValueChip("Bodyweight", selected = kg == 0.0) { kg = 0.0 }
                    ValueChip("+2.5", selected = false) { kg += 2.5 }
                    ValueChip("+5", selected = false) { kg += 5.0 }
                }
            }

            // Media + clipboard.
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.AddAPhoto, null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (mediaPath == null) "Add media" else "Change media")
                }
                OutlinedButton(
                    onClick = {
                        val uri = pastedMediaUri(context)
                        if (uri != null) scope.launch { mediaPath = vm.importMedia(uri) }
                        else message = "Nothing to paste. Copy an image or video first."
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ContentPaste, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Paste from clipboard")
                }
            }
            message?.let { Text(it, color = TextSecondary, fontSize = 12.sp) }

            OutlinedTextField(
                value = muscles, onValueChange = { muscles = it },
                label = { Text("Target muscles (optional)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = notes, onValueChange = { notes = it },
                label = { Text("Notes / form cues") },
                modifier = Modifier.fillMaxWidth()
            )

            // Footer: delete (edit only), cancel, save.
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (existing != null) {
                    IconButton(
                        onClick = { vm.delete(existing.id); onDismiss() },
                        modifier = Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Icon(Icons.Default.DeleteOutline, "Delete exercise", tint = MaterialTheme.colorScheme.error)
                    }
                }
                Spacer(Modifier.weight(1f))
                OutlinedButton(onClick = onDismiss) { Text("Cancel") }
                AccentButton(
                    text = "Save",
                    onClick = {
                        val weightText = if (kg == 0.0) "" else "${formatKg(kg)} kg"
                        if (existing == null) {
                            vm.add(name.trim(), sets, reps, weightText, notes, mediaPath, "", muscles)
                        } else {
                            vm.update(
                                existing.copy(
                                    name = name.trim(), sets = sets, reps = reps, weight = weightText,
                                    notes = notes, targetMuscles = muscles, mediaPath = mediaPath
                                )
                            )
                        }
                        onDismiss()
                    },
                    enabled = name.isNotBlank()
                )
            }
        }
    }
}

@Composable
private fun StepperTile(
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceAlt)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Text(value, color = TextPrimary, fontSize = 30.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RoundStep(Icons.Default.Remove, "Decrease $label", onMinus)
            RoundStep(Icons.Default.Add, "Increase $label", onPlus)
        }
    }
}

@Composable
private fun RoundStep(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(NeonLime.copy(alpha = 0.18f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, description, tint = TextPrimary)
    }
}

@Composable
private fun ValueChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(CircleShape)
            .background(if (selected) NeonLime else Surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(label, color = if (selected) OnLime else TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
