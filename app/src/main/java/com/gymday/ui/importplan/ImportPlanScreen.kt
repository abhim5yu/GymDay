package com.gymday.ui.importplan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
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
    val dayNames = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    Column(Modifier.fillMaxSize().background(Background).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = TextPrimary) }
            Text("Import Workout Plan", fontWeight = FontWeight.Black, fontSize = 20.sp, color = TextPrimary)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = text, onValueChange = { text = it },
            label = { Text("Paste your plan — workouts and nutrition list") },
            modifier = Modifier.fillMaxWidth().weight(1f),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonLime
            )
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { vm.analyze(text) }, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = Color.Black)
        ) {
            Icon(Icons.Default.AutoAwesome, null)
            Spacer(Modifier.width(6.dp))
            Text("Parse Plan", fontWeight = FontWeight.Bold)
        }

        if (preview.isNotEmpty() || nutritionPreview.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Text(
                "PREVIEW — ${preview.size} workout day(s), ${nutritionPreview.size} food item(s)",
                color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .border(1.dp, Border, RoundedCornerShape(16.dp))
                    .background(Surface, RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                preview.forEach { d ->
                    Text(
                        "${dayNames[d.dayOfWeek - 1]}: " +
                            if (d.exercises.isEmpty()) "Rest" else d.exercises.joinToString { "${it.name} ${it.sets}x${it.reps}" },
                        color = TextPrimary, fontSize = 13.sp
                    )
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
