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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import com.gymday.data.PlanPrompt
import com.gymday.data.UserProfile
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
    val context = LocalContext.current
    // Built from the onboarding profile (age, height, weight) so the AI gets the user's real stats.
    val prompt = remember { PlanPrompt.build(UserProfile.load(context)) }
    var promptCopied by remember { mutableStateOf(false) }
    var showPrompt by remember { mutableStateOf(false) }
    val dayNames = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    Column(
        Modifier.fillMaxSize().background(Background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = TextPrimary) }
            Column {
                Text("YOUR PLAN", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("Import workout", color = TextPrimary, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(Modifier.fillMaxWidth().premiumCard(20.dp).padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(38.dp).background(NeonLime.copy(alpha = 0.14f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.AutoAwesome, null, tint = NeonLime)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Bring your plan from any AI", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("ChatGPT · Gemini · other assistants", color = TextSecondary, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Copy the prompt, generate your plan, then paste the response below. Review everything before saving.", color = TextSecondary, fontSize = 13.sp, lineHeight = 19.sp)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { showPrompt = !showPrompt },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                ) {
                    Icon(if (showPrompt) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (showPrompt) "Hide prompt" else "View prompt")
                }
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(prompt))
                        promptCopied = true
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                ) {
                    Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (promptCopied) "Copied" else "Copy prompt")
                }
            }
            if (showPrompt) {
                HorizontalDivider(color = Border, modifier = Modifier.padding(vertical = 8.dp))
                SelectionContainer {
                    Text(
                        prompt,
                        color = TextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp).verticalScroll(rememberScrollState())
                    )
                }
            }
        }

        Column(Modifier.fillMaxWidth()) {
            Text("PASTE YOUR PLAN", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = text, onValueChange = { text = it },
                placeholder = { Text("Paste JSON or an older text plan here…") },
                modifier = Modifier.fillMaxWidth().heightIn(min = 170.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                    focusedBorderColor = NeonLime, unfocusedBorderColor = Border
                )
            )
            Spacer(Modifier.height(10.dp))
            AccentButton(
                text = "Parse plan",
                onClick = { vm.analyze(text) },
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Default.AutoAwesome
            )
        }

        if (error != null) {
            Text(error.orEmpty(), color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }

        if (preview.isNotEmpty() || nutritionPreview.isNotEmpty()) {
            Column(Modifier.fillMaxWidth().premiumCard(20.dp).padding(16.dp)) {
                Text("REVIEW IMPORT", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(5.dp))
                Text("${preview.size} workout days · ${nutritionPreview.size} food items", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                preview.forEachIndexed { index, day ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
                        Text(dayNames[day.dayOfWeek - 1], color = NeonLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (day.exercises.isEmpty()) "Rest day" else day.exercises.joinToString { ex ->
                                buildString {
                                    append(ex.name)
                                    if (ex.reps != "—") append(" ${ex.sets}×${ex.reps}")
                                    if (ex.weight.isNotBlank()) append(" · ${ex.weight}")
                                    if (ex.notes.isNotBlank()) append(" · ${ex.notes.replace("\n", "; ")}")
                                }
                            },
                            color = TextPrimary, fontSize = 13.sp, lineHeight = 18.sp
                        )
                    }
                    if (index != preview.lastIndex) HorizontalDivider(color = Border)
                }
                if (nutritionPreview.isNotEmpty()) {
                    HorizontalDivider(color = Border, modifier = Modifier.padding(vertical = 8.dp))
                    Text("SHOPPING LIST", color = NeonLime, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    nutritionPreview.forEach { food ->
                        Text(
                            "${food.name} · Daily: ${food.daily.ifBlank { "—" }} · Weekly: ${food.weekly.ifBlank { "—" }}",
                            color = TextPrimary, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
            AccentButton(
                text = if (saved) "Plan saved" else "Save plan",
                onClick = { vm.save() },
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}
