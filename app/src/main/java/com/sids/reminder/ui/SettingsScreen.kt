package com.sids.reminder.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(vm: MainViewModel, actions: DeviceActions, modifier: Modifier = Modifier) {
    val settings by vm.settings.collectAsState()
    val perms by vm.perms.collectAsState()
    val voice by vm.voiceStatus.collectAsState()

    LaunchedEffect(Unit) { vm.checkVoice() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SectionTitle("Settings") }

        // ---- Reminders ----
        item {
            SidCard {
                SwitchRow(
                    title = "Reminders",
                    subtitle = "Master switch. When off, no reminder is scheduled or shown.",
                    checked = settings.remindersEnabled,
                    onChange = {
                        vm.setRemindersEnabled(it)
                        if (it && !perms.notifications) actions.requestNotifications()
                    }
                )
            }
        }

        // ---- Voice ----
        item {
            SidCard {
                SwitchRow(
                    title = "Voice reminders",
                    subtitle = "Speak the reminder aloud. Follows your phone's notification volume and Do Not Disturb.",
                    checked = settings.voiceEnabled,
                    onChange = vm::setVoiceEnabled
                )
                Spacer(Modifier.height(12.dp))
                Text("Voice language", color = TextDim, fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LanguageChip("বাংলা (Bengali)", settings.language == "bn") { vm.setLanguage("bn") }
                    LanguageChip("English", settings.language == "en") { vm.setLanguage("en") }
                }
                Spacer(Modifier.height(8.dp))
                val v = voice
                val status = when {
                    v == null -> "Checking installed voices…"
                    !v.engineOk -> "No text-to-speech engine is working on this phone. Voice is unavailable, notifications still work."
                    settings.language == "bn" && !v.bengali && v.english ->
                        "Bengali voice is not installed. English will be spoken instead."
                    settings.language == "bn" && !v.bengali ->
                        "Bengali and English voices are not installed. Reminders will be silent."
                    settings.language == "en" && !v.english ->
                        "English voice is not installed. Reminders will be silent."
                    else -> "Selected voice is installed and ready."
                }
                val problem = v != null && (!v.engineOk || (settings.language == "bn" && !v.bengali) || (settings.language == "en" && !v.english))
                Text(status, color = if (problem) Red else Neon, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                if (problem) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = actions.openVoiceInstall) { Text("Install voice data") }
                }

                Spacer(Modifier.height(14.dp))
                Text("Speaking speed: ${"%.1f".format(settings.speechRate)}x", color = Color.White, fontSize = 15.sp)
                Slider(
                    value = settings.speechRate,
                    onValueChange = vm::setSpeechRate,
                    valueRange = 0.5f..1.5f,
                    colors = SliderDefaults.colors(thumbColor = Neon, activeTrackColor = Neon, inactiveTrackColor = NavyTrack)
                )
                Text("Voice volume: ${(settings.volume * 100).toInt()}%", color = Color.White, fontSize = 15.sp)
                Slider(
                    value = settings.volume,
                    onValueChange = vm::setVolume,
                    valueRange = 0.2f..1.0f,
                    colors = SliderDefaults.colors(thumbColor = Neon, activeTrackColor = Neon, inactiveTrackColor = NavyTrack)
                )
                Text(
                    "Volume here is relative to your phone's own volume.",
                    color = TextDim, fontSize = 13.sp
                )
                Spacer(Modifier.height(10.dp))
                Button(onClick = vm::testVoice, colors = neonButtonColors()) { Text("Test voice") }
            }
        }

        // ---- Snooze ----
        item {
            SidCard {
                Text("Snooze duration", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Used by the Snooze button inside the app. Notifications always offer 5 and 10 minutes.",
                    color = TextDim, fontSize = 13.sp
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 10, 15, 20).forEach { minutes ->
                        LanguageChip("$minutes min", settings.snoozeMin == minutes) { vm.setSnoozeMin(minutes) }
                    }
                }
            }
        }

        // ---- Permissions ----
        item {
            SidCard {
                Text("Permissions", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                PermissionRow(
                    title = "Notification permission",
                    ok = perms.notifications,
                    okText = "Allowed",
                    badText = "Not allowed",
                    buttonText = "Allow",
                    onClick = actions.requestNotifications
                )
                Spacer(Modifier.height(10.dp))
                if (perms.exactRequired) {
                    PermissionRow(
                        title = "Exact alarm permission",
                        ok = perms.exactAllowed,
                        okText = "Allowed",
                        badText = "Not allowed",
                        buttonText = "Open settings",
                        onClick = actions.openExactAlarmSettings
                    )
                    if (!perms.exactAllowed) {
                        Text(
                            "Without it, reminders use Android's flexible timing and may arrive a few minutes late, " +
                                "especially when the phone is idle.",
                            color = TextDim, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                } else {
                    Text("Exact alarm permission", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text("Not required on this Android version. Exact timing is available.", color = Neon, fontSize = 14.sp)
                }
            }
        }

        // ---- Tests ----
        item {
            SidCard {
                Text("Tests", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = vm::testNotification, colors = neonButtonColors()) { Text("Test notification") }
                    OutlinedButton(onClick = vm::testVoice) { Text("Test voice") }
                }
            }
        }

        // ---- Battery explanation ----
        item {
            SidCard {
                Text("About phone battery limits", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Many phones (Samsung, Xiaomi, Oppo, Vivo, Realme, Huawei, Infinix and others) stop apps in the " +
                        "background to save battery. This can delay or even block reminders. No app can fully override it, " +
                        "so reminders cannot be guaranteed on every phone.",
                    color = TextDim, fontSize = 14.sp
                )
                Spacer(Modifier.height(8.dp))
                Text("To make reminders as reliable as possible:", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "1. Allow notifications.\n" +
                        "2. Allow exact alarms (Android 12 and newer).\n" +
                        "3. Set this app's battery use to \"Unrestricted\" or \"No restrictions\".\n" +
                        "4. If your phone has an \"Autostart\" or \"Allow background activity\" option, turn it on for this app.\n" +
                        "5. Do not \"force stop\" the app, because Android cancels its alarms until you open it again.",
                    color = TextDim, fontSize = 14.sp
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = actions.openBatterySettings) { Text("Open battery settings") }
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.foundation.layout.Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = TextDim, fontSize = 13.sp)
        }
        Switch(checked = checked, onCheckedChange = onChange, colors = neonSwitchColors())
    }
}

@Composable
private fun LanguageChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, fontSize = 14.sp) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Neon,
            selectedLabelColor = Navy,
            containerColor = NavyTrack,
            labelColor = Color.White
        )
    )
}

@Composable
private fun PermissionRow(
    title: String,
    ok: Boolean,
    okText: String,
    badText: String,
    buttonText: String,
    onClick: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(if (ok) okText else badText, color = if (ok) Neon else Red, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        if (!ok) {
            Button(onClick = onClick, colors = neonButtonColors()) { Text(buttonText) }
        }
    }
}
