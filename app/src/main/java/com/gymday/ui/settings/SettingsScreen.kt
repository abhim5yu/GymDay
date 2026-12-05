package com.gymday.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gymday.settings.ReminderSettings
import com.gymday.ui.SettingsViewModel
import com.gymday.ui.theme.*
import com.gymday.update.UpdateState
import com.gymday.update.UpdateViewModel

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    vm: SettingsViewModel = hiltViewModel(),
    updateVm: UpdateViewModel = hiltViewModel()
) {
    val reminder by vm.reminder.collectAsState()
    var hour by remember(reminder) { mutableStateOf(reminder.hour.toString()) }
    var minute by remember(reminder) { mutableStateOf(reminder.minute.toString().padStart(2, '0')) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
        focusedBorderColor = NeonLime, unfocusedBorderColor = Border,
        focusedLabelColor = NeonLime, unfocusedLabelColor = TextSecondary
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = TextPrimary) }
            Text("Settings", fontWeight = FontWeight.Black, fontSize = 28.sp, letterSpacing = (-0.5).sp, color = TextPrimary)
        }
        Spacer(Modifier.height(18.dp))

        SectionLabel("Reminder")
        Spacer(Modifier.height(10.dp))
        Column(Modifier.fillMaxWidth().premiumCard(24.dp).padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Daily workout reminder", Modifier.weight(1f), color = TextPrimary, fontWeight = FontWeight.Bold)
                Switch(
                    checked = reminder.enabled, onCheckedChange = { vm.save(reminder.copy(enabled = it)) },
                    colors = SwitchDefaults.colors(checkedTrackColor = NeonLime, checkedThumbColor = Color.Black)
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    hour, { hour = it.take(2) }, label = { Text("Hour (0-23)") },
                    modifier = Modifier.weight(1f), colors = fieldColors, singleLine = true
                )
                OutlinedTextField(
                    minute, { minute = it.take(2) }, label = { Text("Minute") },
                    modifier = Modifier.weight(1f), colors = fieldColors, singleLine = true
                )
            }
            Spacer(Modifier.height(14.dp))
            AccentButton(
                text = "Save reminder time",
                onClick = {
                    vm.save(
                        ReminderSettings(
                            reminder.enabled, hour.toIntOrNull()?.coerceIn(0, 23) ?: 18, minute.toIntOrNull()?.coerceIn(0, 59) ?: 0
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(24.dp))
        SectionLabel("App updates")
        Spacer(Modifier.height(10.dp))
        UpdateCard(updateVm)
    }
}

@Composable
private fun UpdateCard(vm: UpdateViewModel) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current

    Column(Modifier.fillMaxWidth().premiumCard(24.dp).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.SystemUpdate, null, tint = NeonLime)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("D-DAY", color = TextPrimary, fontWeight = FontWeight.ExtraBold)
                Text("Version ${vm.versionName} • build ${vm.currentBuild}", color = TextSecondary, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(14.dp))

        when (val s = state) {
            UpdateState.Idle -> Unit
            UpdateState.Checking -> {
                LinearProgressIndicator(Modifier.fillMaxWidth(), color = NeonLime, trackColor = SurfaceAlt)
                Spacer(Modifier.height(10.dp))
                Text("Checking GitHub…", color = TextSecondary, fontSize = 13.sp)
            }
            UpdateState.UpToDate -> Text("You're on the latest version.", color = NeonLime, fontWeight = FontWeight.Bold)
            is UpdateState.Available -> {
                Text("Update available: ${s.release.title}", color = TextPrimary, fontWeight = FontWeight.Bold)
                if (s.release.sizeBytes > 0) {
                    Text("%.1f MB".format(s.release.sizeBytes / 1_048_576.0), color = TextSecondary, fontSize = 13.sp)
                }
                if (s.release.notes.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(s.release.notes, color = TextSecondary, fontSize = 12.sp, maxLines = 6, overflow = TextOverflow.Ellipsis)
                }
            }
            is UpdateState.Downloading -> {
                Text("Downloading… ${(s.progress * 100).toInt()}%", color = TextPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(progress = { s.progress }, modifier = Modifier.fillMaxWidth(), color = NeonLime, trackColor = SurfaceAlt)
            }
            is UpdateState.Ready -> Text("Download complete. Ready to install.", color = NeonLime, fontWeight = FontWeight.Bold)
            is UpdateState.Error -> Text(s.message, color = Color(0xFFFF6B6B), fontSize = 13.sp)
        }

        Spacer(Modifier.height(14.dp))
        when (val s = state) {
            is UpdateState.Available -> AccentButton(
                "Download update", { vm.download() }, Modifier.fillMaxWidth(), Icons.Default.Download
            )
            is UpdateState.Ready -> AccentButton(
                "Install update",
                {
                    // Android asks once for "install unknown apps" permission for this app.
                    if (vm.canInstall()) context.startActivity(vm.installIntent(s.file))
                    else context.startActivity(vm.unknownSourcesIntent())
                },
                Modifier.fillMaxWidth(), Icons.Default.SystemUpdate
            )
            is UpdateState.Downloading -> AccentButton("Downloading…", {}, Modifier.fillMaxWidth(), enabled = false)
            UpdateState.Checking -> AccentButton("Checking…", {}, Modifier.fillMaxWidth(), enabled = false)
            else -> AccentButton(
                "Check for updates", { vm.check() }, Modifier.fillMaxWidth(), Icons.Default.Refresh
            )
        }
    }
}
