package com.gymday.ui.importplan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import com.gymday.data.PlanPrompt
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gymday.ui.theme.*

@Composable
fun ImportPlanScreen(onBack: () -> Unit, vm: ImportPlanViewModel = hiltViewModel()) {
    var text by remember { mutableStateOf("") }
    val preview by vm.preview.collectAsState()
    val nutritionPreview by vm.nutritionPreview.collectAsState()
    val saved by vm.saved.collectAsState()
    val error by vm.error.collectAsState()
    val clipboard = LocalClipboardManager.current
    var promptCopied by remember { mutableStateOf(false) }
    var showPrompt by remember { mutableStateOf(false) }
    val dayNames = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    Column(Modifier.fillMaxSize().background(Background).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = TextPrimary) }
            Text("Import Workout Plan", fontWeight = FontWeight.Black, fontSize = 20.sp, color = TextPrimary)
        }
        Spacer(Modifier.height(10.dp))
        Column(
            Modifier.fillMaxWidth()
                .border(1.dp, Border, RoundedCornerShape(16.dp))
                .background(Surface, RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Text("HOW TO IMPORT YOUR PLAN", color = NeonLime, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text(
                "1. Copy the prompt below.  2. Paste it into your favourite AI app.  3. Copy the AI's JSON response and paste it in the box below.  4. Tap Parse Plan, review, then Save Plan.",
                color = TextPrimary, fontSize = 13.sp
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { showPrompt = !showPrompt }) {
                    Text(if (showPrompt) "Hide required prompt" else "View required prompt", color = TextPrimary)
                }
                Spacer(Modifier.weight(1f))
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(PlanPrompt.TEXT))
                        promptCopied = true
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                ) { Text(if (promptCopied) "Copied ✓" else "Copy prompt") }
            }
            if (showPrompt) {
                Spacer(Modifier.height(6.dp))
                SelectionContainer {
                    Text(
                        PlanPrompt.TEXT,
                        color = TextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 190.dp).verticalScroll(rememberScrollState())
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = text, onValueChange = { text = it },
            label = { Text("Paste JSON or an older text plan") },
            modifier = Modifier.fillMaxWidth().weight(1f),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonLime
            )
        )
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { vm.analyze(text) }, modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = Color.Black)
            ) {
                Icon(Icons.Default.AutoAwesome, null)
                Spacer(Modifier.width(6.dp))
                Text("Parse Plan", fontWeight = FontWeight.Bold)
            }
        }
        if (error != null) {
            Spacer(Modifier.height(8.dp))
            Text(error.orEmpty(), color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }

        if (preview.isNotEmpty() || nutritionPreview.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Text(
                "PREVIEW — ${preview.size} workout day(s), ${nutritionPreview.size} shopping item(s)",
                color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Column(
                Modifier.fillMaxWidth().weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .border(1.dp, Border, RoundedCornerShape(16.dp))
                    .background(Surface, RoundedCornerShape(16.dp)).padding(14.dp)
            ) {
                preview.forEach { day ->
                    Text(
                        "${dayNames[day.dayOfWeek - 1]}: " +
                            if (day.exercises.isEmpty()) "Rest" else day.exercises.joinToString { ex ->
                                buildString {
                                    append(ex.name)
                                    if (ex.reps != "—") append(" ${ex.sets}x${ex.reps}")
                                    if (ex.weight.isNotBlank()) append(" • ${ex.weight}")
                                    if (ex.notes.isNotBlank()) append(" • ${ex.notes.replace("\n", "; ")}")
                                }
                            },
                        color = TextPrimary, fontSize = 13.sp
                    )
                    Spacer(Modifier.height(5.dp))
                }
                if (nutritionPreview.isNotEmpty()) {
                    if (preview.isNotEmpty()) Spacer(Modifier.height(10.dp))
                    Text("SHOPPING LIST", color = NeonLime, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    nutritionPreview.forEach { food ->
                        Text(
                            "${food.name} • Daily: ${food.daily.ifBlank { "—" }} • Buy weekly: ${food.weekly.ifBlank { "—" }}",
                            color = TextPrimary, fontSize = 13.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { vm.save() }, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = Color.Black)
            ) { Text(if (saved) "Saved ✓" else "Save Plan", fontWeight = FontWeight.Bold) }
        }
    }
}
