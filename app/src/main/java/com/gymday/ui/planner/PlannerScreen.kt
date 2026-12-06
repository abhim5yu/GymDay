package com.gymday.ui.planner

import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.gymday.data.PlannerExerciseEntity
import com.gymday.data.PlannerWorkoutEntity
import com.gymday.ui.PlannerViewModel
import com.gymday.ui.common.MediaFullscreenDialog
import com.gymday.ui.theme.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val dayShort = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
private val dayLong = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
private val dayColors = listOf(Color(0xFFD5F5DE), Color(0xFFE6DCFF), Color(0xFFFFDCC8), Color(0xFFC9F2D7), Color(0xFFFFF1B3))

@Composable
fun PlannerScreen(
    themeMode: String,
    onThemeChange: (String) -> Unit,
    onSettings: () -> Unit,
    onNutrition: () -> Unit,
    vm: PlannerViewModel = hiltViewModel()
) {
    var tab by remember { mutableStateOf("home") }
    var selectedDay by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1) }
    val workouts by vm.workouts.collectAsState()
    val scheduledIds by vm.scheduledIds(selectedDay).collectAsState(initial = emptyList())
    val tomorrowIds by vm.scheduledIds(Calendar.getInstance().get(Calendar.DAY_OF_WEEK) % 7).collectAsState(initial = emptyList())
    var showWorkoutDialog by remember { mutableStateOf(false) }
    var editingWorkout by remember { mutableStateOf<PlannerWorkoutEntity?>(null) }
    var viewMode by remember { mutableStateOf("f") }
    var aiRequest by remember { mutableStateOf("Build me a 4-day push/pull/legs plan for muscle gain, 45 minutes per session.") }
    var aiJson by remember { mutableStateOf("") }
    var aiPromptExpanded by remember { mutableStateOf(false) }
    var parsedCount by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var aiError by remember { mutableStateOf<String?>(null) }
    var pendingImport by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val message by vm.message.collectAsState()
    val context = LocalContext.current

    // Workout library: scroll state shared with drag-and-drop (auto-scroll) + collapsed cards.
    val libraryScroll = rememberScrollState()
    val reorderHost = remember(libraryScroll) { ReorderScrollHost(libraryScroll) }
    val collapsedWorkouts = remember { mutableStateMapOf<Long, Boolean>() }

    val selectedWorkouts = workouts.filter { it.id in scheduledIds }
    val selectedExerciseFlows = remember(selectedWorkouts.map { it.id }) { selectedWorkouts.map { vm.exercises(it.id) } }
    val selectedExercises by remember(selectedWorkouts.map { it.id }) {
        if (selectedExerciseFlows.isEmpty()) flowOf(emptyList<PlannerExerciseEntity>())
        else combine(selectedExerciseFlows) { lists -> lists.flatMap { it } }
    }.collectAsState(initial = emptyList())
    val completedCount = selectedExercises.count { it.isCompleted }
    val completionPercent = if (selectedExercises.isEmpty()) 0 else completedCount * 100 / selectedExercises.size
    val tomorrowWorkouts = workouts.filter { it.id in tomorrowIds }

    Column(Modifier.fillMaxSize().background(Background)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date()), color = TextSecondary, fontSize = 12.sp)
                Text("GymDay", color = TextPrimary, fontSize = 31.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
            }
            IconButton(onClick = {
                val next = when (themeMode) { "system" -> "light"; "light" -> "dark"; else -> "system" }
                onThemeChange(next)
            }) {
                Icon(when (themeMode) { "light" -> Icons.Default.LightMode; "dark" -> Icons.Default.DarkMode; else -> Icons.Default.BrightnessAuto }, "Change theme", tint = TextPrimary)
            }
            IconButton(onClick = onNutrition) { Icon(Icons.Default.ShoppingCart, "Nutrition", tint = TextPrimary) }
            IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, "Settings", tint = TextPrimary) }
        }

        when (tab) {
            "home" -> {
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        dayShort.forEachIndexed { index, day ->
                            val cal = Calendar.getInstance()
                            cal.add(Calendar.DAY_OF_YEAR, index - (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1))
                            val chosen = selectedDay == index
                            Column(
                                Modifier.width(52.dp).clip(RoundedCornerShape(26.dp))
                                    .background(if (chosen) NeonLime else SurfaceAlt)
                                    .clickable { selectedDay = index }
                                    .padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(day, color = if (chosen) OnLime else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Text(cal.get(Calendar.DAY_OF_MONTH).toString(), color = if (chosen) OnLime else TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(NeonLime).clickable { tab = "workouts" }.padding(20.dp)) {
                        Text(if (selectedDay == Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1) "Today's workout" else "${dayLong[selectedDay]}'s workout", color = OnLime.copy(alpha = .75f), fontSize = 14.sp)
                        Text(selectedWorkouts.joinToString(" + ") { it.name }.ifBlank { "Rest day" }, color = OnLime, fontSize = 30.sp, fontWeight = FontWeight.Black, lineHeight = 34.sp)
                        Text(if (selectedWorkouts.isEmpty()) "Nothing planned" else "${selectedWorkouts.size} workout categories", color = OnLime, fontSize = 13.sp)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(Modifier.weight(1f).heightIn(min = 120.dp).premiumCard(22.dp).padding(16.dp)) {
                            Icon(Icons.Default.CalendarMonth, null, tint = Mint)
                            Spacer(Modifier.height(12.dp))
                            Text(tomorrowWorkouts.joinToString(" + ") { it.name }.ifBlank { "Rest day" }, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("Tomorrow", color = TextSecondary, fontSize = 12.sp)
                        }
                        Column(Modifier.weight(1f).heightIn(min = 120.dp).premiumCard(22.dp).padding(16.dp)) {
                            Icon(Icons.Default.CheckCircle, null, tint = NeonLime)
                            Spacer(Modifier.height(12.dp))
                            Text("$completionPercent%", color = TextPrimary, fontSize = 30.sp, fontWeight = FontWeight.Black)
                            Text("$completedCount / ${selectedExercises.size} completed", color = TextSecondary, fontSize = 12.sp)
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { completionPercent / 100f },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                color = NeonLime,
                                trackColor = SurfaceAlt
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Today's exercises", Modifier.weight(1f), color = TextPrimary, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        listOf("f", "l", "g").forEach { mode ->
                            IconButton(onClick = { viewMode = mode }) {
                                Icon(when (mode) { "f" -> Icons.Default.ViewAgenda; "l" -> Icons.Default.ViewList; else -> Icons.Default.FormatListNumbered }, null, tint = if (viewMode == mode) NeonLime else TextSecondary)
                            }
                        }
                    }
                    if (selectedWorkouts.isEmpty()) {
                        EmptyPlannerCard("Rest day", "Choose a workout category in the Workouts tab.")
                    } else {
                        selectedWorkouts.forEachIndexed { index, workout ->
                            HomeWorkoutBlock(workout, viewMode, vm, index)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }

            "workouts" -> {
                Column(Modifier.weight(1f)) {
                    Row(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("WORKOUT LIBRARY", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Text("My workouts", color = TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        }
                        FilledTonalButton(onClick = { editingWorkout = null; showWorkoutDialog = true }) {
                            Icon(Icons.Default.Add, null); Spacer(Modifier.width(4.dp)); Text("New workout")
                        }
                    }
                    if (workouts.isEmpty()) {
                        EmptyPlannerCard("No workouts yet", "Create a workout category, then add exercises and choose its training days.")
                    } else {
                        CompositionLocalProvider(LocalReorderScroll provides reorderHost) {
                            Column(
                                Modifier.weight(1f)
                                    .onGloballyPositioned { c ->
                                        val top = c.positionInWindow().y
                                        reorderHost.viewTop = top
                                        reorderHost.viewBottom = top + c.size.height
                                    }
                                    .verticalScroll(libraryScroll)
                                    .padding(horizontal = 18.dp)
                            ) {
                                // Long-press the header to drag a workout; tap the header to collapse/expand.
                                ReorderableColumn(
                                    items = workouts,
                                    itemKey = { it.id },
                                    onReorder = { vm.reorderWorkouts(it.map { w -> w.id }) },
                                    spacing = 10.dp,
                                    grabHeight = 64.dp,
                                    endExclusion = 62.dp,
                                    placeholderRadius = 22.dp,
                                    onTap = { w -> collapsedWorkouts[w.id] = !(collapsedWorkouts[w.id] ?: false) }
                                ) { workout, isDragging ->
                                    WorkoutLibraryCard(
                                        workout = workout, vm = vm,
                                        expanded = collapsedWorkouts[workout.id] != true,
                                        isDragging = isDragging,
                                        onEdit = { editingWorkout = workout; showWorkoutDialog = true }
                                    )
                                }
                                Spacer(Modifier.height(16.dp))
                            }
                        }
                    }
                }
            }

            else -> {
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("AI IMPORT", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("Build your plan with AI", color = TextPrimary, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("Copy the prompt into ChatGPT, Gemini or another AI. Paste its JSON reply here.", color = TextSecondary, fontSize = 13.sp)
                    OutlinedTextField(aiRequest, { aiRequest = it }, label = { Text("Your request") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            clipboard.setText(AnnotatedString(aiPrompt(aiRequest)))
                            parsedCount = null
                        }, modifier = Modifier.weight(1f)) { Icon(Icons.Default.ContentPaste, null); Spacer(Modifier.width(5.dp)); Text("Copy prompt") }
                        OutlinedButton(onClick = { aiJson = AI_EXAMPLE }, modifier = Modifier.weight(1f)) { Text("Use example") }
                    }
                    OutlinedButton(onClick = { aiPromptExpanded = !aiPromptExpanded }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (aiPromptExpanded) "Hide prompt preview" else "Show prompt preview")
                    }
                    if (aiPromptExpanded) SelectionContainerText(aiPrompt(aiRequest))
                    OutlinedTextField(aiJson, { aiJson = it; parsedCount = null; aiError = null }, label = { Text("Paste AI JSON") }, modifier = Modifier.fillMaxWidth(), minLines = 8)
                    Button(onClick = {
                        runCatching { vm.parsePlan(aiJson) }
                            .onSuccess { parsedCount = it.size to it.sumOf { p -> p.exercises.size }; aiError = null }
                            .onFailure { parsedCount = null; aiError = it.message ?: "Invalid workout JSON." }
                    }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.AutoAwesome, null); Spacer(Modifier.width(8.dp)); Text("Validate plan") }
                    aiError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                    parsedCount?.let { (w, e) ->
                        Text("Ready to import: $w workouts · $e exercises", color = Mint, fontWeight = FontWeight.SemiBold)
                        Button(onClick = {
                            if (workouts.isEmpty()) { vm.importPlan(aiJson, false); tab = "workouts" }
                            else pendingImport = true
                        }, modifier = Modifier.fillMaxWidth()) { Text("Import workouts") }
                    }
                    message?.let { Text(it, color = TextSecondary, fontSize = 12.sp) }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }

        NavigationBar(containerColor = SurfaceAlt) {
            NavigationBarItem(selected = tab == "home", onClick = { tab = "home" }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Today") })
            NavigationBarItem(selected = tab == "workouts", onClick = { tab = "workouts" }, icon = { Icon(Icons.Default.FitnessCenter, null) }, label = { Text("Workouts") })
            NavigationBarItem(selected = tab == "ai", onClick = { tab = "ai" }, icon = { Icon(Icons.Default.AutoAwesome, null) }, label = { Text("AI import") })
        }
    }

    if (showWorkoutDialog) {
        WorkoutNameDialog(
            initial = editingWorkout?.name.orEmpty(),
            onDismiss = { showWorkoutDialog = false },
            onSave = { name ->
                if (editingWorkout == null) vm.addWorkout(name) else vm.renameWorkout(editingWorkout!!.id, name)
                showWorkoutDialog = false
            },
            onDelete = if (editingWorkout == null) null else ({
                vm.deleteWorkout(editingWorkout!!.id)
                showWorkoutDialog = false
            })
        )
    }
    if (pendingImport) {
        AlertDialog(
            onDismissRequest = { pendingImport = false },
            title = { Text("Import workout plan") },
            text = { Text("Replace your existing workout library, or add these categories without deleting anything?") },
            confirmButton = { TextButton(onClick = { vm.importPlan(aiJson, true); pendingImport = false; tab = "workouts" }) { Text("Replace old plan") } },
            dismissButton = { Row { TextButton(onClick = { vm.importPlan(aiJson, false); pendingImport = false; tab = "workouts" }) { Text("Keep and add") }; TextButton(onClick = { pendingImport = false }) { Text("Cancel") } } }
        )
    }
}

@Composable
private fun HomeWorkoutBlock(workout: PlannerWorkoutEntity, mode: String, vm: PlannerViewModel, index: Int) {
    val exercises by vm.exercises(workout.id).collectAsState(initial = emptyList())
    // Tapping the image opens the reference full screen; tapping anywhere else on the row toggles done.
    var viewingMedia by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxWidth().premiumCard(22.dp).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(workout.name, Modifier.weight(1f), color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("${exercises.count { it.isCompleted }}/${exercises.size}", color = NeonLime, fontWeight = FontWeight.Bold)
        }
        if (exercises.isEmpty()) Text("No exercises yet.", color = TextSecondary, fontSize = 12.sp)
        else exercises.forEachIndexed { i, item ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(if (mode == "g") dayColors[index % dayColors.size].copy(alpha = .25f) else SurfaceAlt)
                    .clickable { vm.updateExercise(item.copy(isCompleted = !item.isCompleted)) }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (mode == "g") Text("${i + 1}", Modifier.padding(end = 10.dp), color = NeonLime, fontWeight = FontWeight.Bold)
                if (mode != "l") {
                    if (item.mediaPath != null) AsyncImage(
                        File(item.mediaPath), item.name,
                        Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)).clickable { viewingMedia = item.mediaPath },
                        contentScale = ContentScale.Crop
                    )
                    else Box(Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)).background(Surface), contentAlignment = Alignment.Center) { Icon(Icons.Default.FitnessCenter, null, tint = TextSecondary) }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.name, color = if (item.isCompleted) TextSecondary else TextPrimary, fontWeight = FontWeight.SemiBold)
                    Text("${item.sets} × ${item.reps}${if (item.weightKg > 0) " · ${item.weightKg} kg" else " · Bodyweight"}", color = TextSecondary, fontSize = 12.sp)
                }
                Checkbox(item.isCompleted, onCheckedChange = { vm.updateExercise(item.copy(isCompleted = it)) })
            }
        }
    }
    viewingMedia?.let { path -> MediaFullscreenDialog(path) { viewingMedia = null } }
}

@Composable
private fun WorkoutLibraryCard(
    workout: PlannerWorkoutEntity,
    vm: PlannerViewModel,
    expanded: Boolean,
    isDragging: Boolean,
    onEdit: () -> Unit
) {
    var pendingDeleteExercise by remember { mutableStateOf<PlannerExerciseEntity?>(null) }
    var editingExercise by remember { mutableStateOf<PlannerExerciseEntity?>(null) }
    var showExerciseDialog by remember { mutableStateOf(false) }
    var addingExercise by remember { mutableStateOf(false) }
    var exerciseName by remember { mutableStateOf("") }
    var sets by remember { mutableStateOf("3") }
    var reps by remember { mutableStateOf("10") }
    var kg by remember { mutableStateOf("0") }
    var mediaPath by remember { mutableStateOf<String?>(null) }
    val exercises by vm.exercises(workout.id).collectAsState(initial = emptyList())

    Column(
        Modifier.fillMaxWidth()
            .premiumCard(22.dp)
            .then(if (isDragging) Modifier.border(1.5.dp, NeonLime, RoundedCornerShape(22.dp)) else Modifier)
            .padding(14.dp)
    ) {
        // Header: tap = collapse/expand, long-press = drag the whole workout (handled by the parent list).
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(15.dp)).background(Lavender.copy(alpha = .18f)), contentAlignment = Alignment.Center) {
                Text(workout.name.take(1).uppercase(), color = Lavender, fontWeight = FontWeight.Black, fontSize = 20.sp)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(workout.name, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("${exercises.size} exercises", color = TextSecondary, fontSize = 12.sp)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Edit workout", tint = TextSecondary) }
        }
        if (expanded) {
            Text("REPEAT ON", Modifier.padding(top = 8.dp), color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                dayShort.forEachIndexed { day, label ->
                    val selected by vm.scheduledIds(day).collectAsState(initial = emptyList())
                    FilterChip(
                        selected = workout.id in selected,
                        onClick = { vm.schedule(day, workout.id, workout.id !in selected) },
                        label = { Text(label) }
                    )
                }
            }
            HorizontalDivider(color = Border, modifier = Modifier.padding(vertical = 8.dp))
            // Long-press an exercise (thumbnail/name area) to drag it; Edit/Delete stay independent.
            ReorderableColumn(
                items = exercises,
                itemKey = { it.id },
                onReorder = { vm.reorderExercises(workout.id, it.map { e -> e.id }) },
                endExclusion = 96.dp
            ) { item, dragging ->
                Row(
                    Modifier.fillMaxWidth()
                        .then(
                            if (dragging) Modifier.clip(RoundedCornerShape(16.dp)).background(SurfaceAlt)
                                .border(1.5.dp, NeonLime, RoundedCornerShape(16.dp))
                            else Modifier
                        )
                        .padding(vertical = 4.dp, horizontal = if (dragging) 6.dp else 0.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.mediaPath != null) AsyncImage(File(item.mediaPath), item.name, Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
                    else Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(SurfaceAlt), contentAlignment = Alignment.Center) { Icon(Icons.Default.FitnessCenter, null, tint = TextSecondary) }
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.name, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("${item.sets} × ${item.reps} · ${item.weightKg} kg", color = TextSecondary, fontSize = 11.sp)
                    }
                    IconButton(onClick = {
                        editingExercise = item
                        exerciseName = item.name; sets = item.sets.toString(); reps = item.reps.toString(); kg = item.weightKg.toString(); mediaPath = item.mediaPath
                        addingExercise = false; showExerciseDialog = true
                    }) { Icon(Icons.Default.Edit, "Edit exercise", tint = TextSecondary) }
                    IconButton(onClick = { pendingDeleteExercise = item }) { Icon(Icons.Default.Delete, "Delete exercise", tint = DangerRed) }
                }
            }
            OutlinedButton(onClick = {
                editingExercise = null; exerciseName = ""; sets = "3"; reps = "10"; kg = "0"; mediaPath = null
                addingExercise = true; showExerciseDialog = true
            }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp)); Text("Add exercise") }
        }
    }

    pendingDeleteExercise?.let { pending ->
        AlertDialog(
            onDismissRequest = { pendingDeleteExercise = null },
            title = { Text("Delete exercise?") },
            text = { Text("Delete '${pending.name}' from ${workout.name}?") },
            confirmButton = { TextButton(onClick = { vm.deleteExercise(pending.id); pendingDeleteExercise = null }) { Text("Delete", color = DangerRed) } },
            dismissButton = { TextButton(onClick = { pendingDeleteExercise = null }) { Text("Cancel") } }
        )
    }

    if (showExerciseDialog) {
        ExerciseEditorDialog(
            initial = editingExercise,
            onImportMedia = { uri -> vm.importMedia(uri) },
            onDismiss = { showExerciseDialog = false },
            onSave = { name, s, r, weight, path ->
                if (editingExercise == null) vm.addExercise(workout.id, name, s, r, weight, path)
                else vm.updateExercise(editingExercise!!.copy(name = name, sets = s, reps = r, weightKg = weight, mediaPath = path))
                showExerciseDialog = false
            },
            onDelete = if (editingExercise == null) null else ({
                vm.deleteExercise(editingExercise!!.id); showExerciseDialog = false
            })
        )
    }
}

@Composable
private fun WorkoutNameDialog(initial: String, onDismiss: () -> Unit, onSave: (String) -> Unit, onDelete: (() -> Unit)?) {
    var name by remember(initial) { mutableStateOf(initial) }
    var confirmDelete by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.isBlank()) "New workout" else "Edit workout") },
        text = { OutlinedTextField(name, { name = it }, label = { Text("Workout name") }, singleLine = true) },
        confirmButton = { TextButton(onClick = { if (name.isNotBlank()) onSave(name.trim()) }, enabled = name.isNotBlank()) { Text("Save") } },
        dismissButton = { Row(verticalAlignment = Alignment.CenterVertically) {
            if (onDelete != null) TextButton(onClick = { confirmDelete = true }) { Text("Delete", color = DangerRed) }
            TextButton(onClick = onDismiss) { Text("Cancel") }
        } }
    )
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete workout?") },
            text = { Text("This also removes its exercise list and scheduled days.") },
            confirmButton = { TextButton(onClick = { confirmDelete = false; onDelete?.invoke() }) { Text("Delete", color = DangerRed) } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ExerciseEditorDialog(
    initial: PlannerExerciseEntity?,
    onImportMedia: suspend (Uri) -> String,
    onDismiss: () -> Unit,
    onSave: (String, Int, Int, Double, String?) -> Unit,
    onDelete: (() -> Unit)?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var sets by remember(initial) { mutableStateOf(initial?.sets?.toString() ?: "3") }
    var reps by remember(initial) { mutableStateOf(initial?.reps?.toString() ?: "10") }
    var kg by remember(initial) { mutableStateOf(initial?.weightKg?.toString() ?: "0") }
    var media by remember(initial) { mutableStateOf(initial?.mediaPath) }
    var fullscreen by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var pasteMessage by remember { mutableStateOf<String?>(null) }
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) scope.launch { media = onImportMedia(uri) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add exercise" else "Edit exercise") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Exercise name") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(sets, { sets = it }, label = { Text("Sets") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(reps, { reps = it }, label = { Text("Reps") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(kg, { kg = it }, label = { Text("Weight (kg)") }, singleLine = true)
                if (media != null) {
                    AsyncImage(
                        File(media!!), "Exercise reference",
                        Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(14.dp)).clickable { fullscreen = true },
                        contentScale = ContentScale.Crop
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { fullscreen = true }) { Text("View full screen") }
                        TextButton(onClick = { media = null }) { Text("Remove reference") }
                    }
                }
                OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)) }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Image, null); Spacer(Modifier.width(6.dp)); Text(if (media == null) "Add image / GIF / video" else "Change reference")
                }
                OutlinedButton(onClick = {
                    val clip = clipboard?.primaryClip
                    val uri = if (clip != null && clip.itemCount > 0) clip.getItemAt(0).uri else null
                    if (uri == null) pasteMessage = "No image or video URI found on clipboard."
                    else scope.launch { runCatching { onImportMedia(uri) }.onSuccess { media = it; pasteMessage = "Reference pasted." }.onFailure { pasteMessage = it.message ?: "Paste failed." } }
                }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.ContentPaste, null); Spacer(Modifier.width(6.dp)); Text("Paste from clipboard")
                }
                pasteMessage?.let { Text(it, color = TextSecondary, fontSize = 11.sp) }
            }
        },
        confirmButton = { TextButton(onClick = {
            if (name.isNotBlank()) onSave(name.trim(), sets.toIntOrNull()?.coerceAtLeast(1) ?: 3, reps.toIntOrNull()?.coerceAtLeast(1) ?: 10, kg.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0, media)
        }, enabled = name.isNotBlank()) { Text("Save") } },
        dismissButton = { Row {
            if (onDelete != null) TextButton(onClick = { confirmDelete = true }) { Text("Delete", color = DangerRed) }
            TextButton(onClick = onDismiss) { Text("Cancel") }
        } }
    )
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete exercise?") },
            text = { Text("This exercise will be removed from this workout.") },
            confirmButton = { TextButton(onClick = { confirmDelete = false; onDelete?.invoke() }) { Text("Delete", color = DangerRed) } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
    if (fullscreen && media != null) MediaFullscreenDialog(media!!) { fullscreen = false }
}

@Composable
private fun EmptyPlannerCard(title: String, body: String) {
    Column(Modifier.fillMaxWidth().premiumCard(22.dp).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.FitnessCenter, null, tint = TextSecondary, modifier = Modifier.size(32.dp))
        Spacer(Modifier.height(8.dp))
        Text(title, color = TextPrimary, fontWeight = FontWeight.Bold)
        Text(body, color = TextSecondary, fontSize = 12.sp)
    }
}

@Composable
private fun SelectionContainerText(value: String) {
    Surface(Modifier.fillMaxWidth(), color = SurfaceAlt, shape = RoundedCornerShape(16.dp)) {
        Text(value, Modifier.padding(12.dp), color = TextPrimary, fontSize = 11.sp)
    }
}

private fun aiPrompt(request: String): String = """You are a fitness coach. Create a workout plan for this request:
"$request"

Reply with ONLY valid JSON (no markdown, no explanation) in exactly this format:
{
  "workouts": [
    {
      "name": "Chest",
      "days": ["Mon", "Thu"],
      "exercises": [
        { "name": "Bench Press", "sets": 4, "reps": 8, "weight": 60 },
        { "name": "Push-ups", "sets": 3, "reps": 15, "weight": 0 }
      ]
    }
  ]
}

Rules:
- "name": workout/category name (e.g. Chest, Back, Legs)
- "days": repeat days, from Sun, Mon, Tue, Wed, Thu, Fri, Sat
- "sets", "reps": whole numbers; for timed exercises use reps 1
- "weight": kilograms, 0 for bodyweight
- List exercises in workout order"""

private const val AI_EXAMPLE = """{
  "workouts": [
    { "name": "Push", "days": ["Mon", "Thu"], "exercises": [
      { "name": "Bench Press", "sets": 4, "reps": 8, "weight": 60 },
      { "name": "Overhead Press", "sets": 3, "reps": 10, "weight": 35 },
      { "name": "Triceps Pushdown", "sets": 3, "reps": 12, "weight": 25 }
    ] },
    { "name": "Pull", "days": ["Tue", "Fri"], "exercises": [
      { "name": "Lat Pulldown", "sets": 4, "reps": 10, "weight": 50 },
      { "name": "Seated Row", "sets": 3, "reps": 12, "weight": 45 }
    ] },
    { "name": "Legs", "days": ["Wed", "Sat"], "exercises": [
      { "name": "Back Squat", "sets": 4, "reps": 8, "weight": 80 },
      { "name": "Plank", "sets": 3, "reps": 1, "weight": 0 }
    ] }
  ]
}"""
