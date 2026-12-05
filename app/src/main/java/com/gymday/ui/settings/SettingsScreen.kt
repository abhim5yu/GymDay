package com.gymday.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gymday.settings.ReminderSettings
import com.gymday.ui.SettingsViewModel
import com.gymday.ui.theme.*

@Composable
fun SettingsScreen(onBack: () -> Unit, vm: SettingsViewModel = hiltViewModel()) {
    val reminder by vm.reminder.collectAsState()
    var hour by remember(reminder) { mutableStateOf(reminder.hour.toString()) }
    var minute by remember(reminder) { mutableStateOf(reminder.minute.toString().padStart(2, '0')) }
    Column(Modifier.fillMaxSize().background(Background).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = TextPrimary) }
            Text("Settings", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = TextPrimary)
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Daily workout reminder", Modifier.weight(1f), color = TextPrimary)
            Switch(
                checked = reminder.enabled, onCheckedChange = { vm.save(reminder.copy(enabled = it)) },
                colors = SwitchDefaults.colors(checkedTrackColor = NeonLime)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                hour, { hour = it.take(2) }, label = { Text("Hour (0-23)") }, modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonLime
                )
            )
            OutlinedTextField(
                minute, { minute = it.take(2) }, label = { Text("Minute") }, modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonLime
                )
            )
        }
        Button(
            onClick = {
                vm.save(
                    ReminderSettings(
                        reminder.enabled, hour.toIntOrNull()?.coerceIn(0, 23) ?: 18, minute.toIntOrNull()?.coerceIn(0, 59) ?: 0
                    )
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = androidx.compose.ui.graphics.Color.Black)
        ) { Text("Save reminder time") }
    }
}
