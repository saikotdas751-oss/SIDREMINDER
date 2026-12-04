package com.sids.reminder.ui

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sids.reminder.data.RoutineItem
import com.sids.reminder.logic.Logic

@Composable
fun RoutineScreen(vm: MainViewModel, modifier: Modifier = Modifier) {
    val routine by vm.routine.collectAsState()
    var editing by remember { mutableStateOf<RoutineItem?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<RoutineItem?>(null) }
    var confirmRestore by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle("Daily routine", Modifier.weight(1f))
                    TextButton(onClick = { confirmRestore = true }) {
                        Text("Restore defaults", color = Red, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            items(routine, key = { it.id }) { item ->
                RoutineCard(
                    item = item,
                    onToggleReminder = { vm.setReminderOn(item, it) },
                    onEdit = { editing = item },
                    onDelete = { deleting = item }
                )
            }
        }

        FloatingActionButton(
            onClick = { creating = true },
            containerColor = Neon,
            contentColor = Navy,
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add routine item")
        }
    }

    if (creating) {
        EditorDialog(
            initial = null,
            onDismiss = { creating = false },
            onSave = { vm.saveItem(it); creating = false }
        )
    }
    editing?.let { item ->
        EditorDialog(
            initial = item,
            onDismiss = { editing = null },
            onSave = { vm.saveItem(it); editing = null }
        )
    }
    deleting?.let { item ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            containerColor = NavyCard,
            title = { Text("Delete \"${item.title}\"?", color = Color.White) },
            text = {
                Text(
                    "This removes the task, its reminder and its completion history.",
                    color = TextDim
                )
            },
            confirmButton = {
                TextButton(onClick = { vm.deleteItem(item.id); deleting = null }) {
                    Text("Delete", color = Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } }
        )
    }
    if (confirmRestore) {
        AlertDialog(
            onDismissRequest = { confirmRestore = false },
            containerColor = NavyCard,
            title = { Text("Restore default routine?", color = Color.White) },
            text = {
                Text(
                    "Your edits and any tasks you added will be replaced by the original 11-item routine. " +
                        "Your completion history for the default tasks is kept.",
                    color = TextDim
                )
            },
            confirmButton = {
                TextButton(onClick = { vm.restoreDefaults(); confirmRestore = false }) {
                    Text("Restore", color = Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { confirmRestore = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun RoutineCard(
    item: RoutineItem,
    onToggleReminder: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    SidCard {
        Text(Logic.fmtRange(item), color = Neon, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text(item.title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text(item.message, color = TextDim, fontSize = 14.sp, maxLines = 2)
        Spacer(Modifier.height(4.dp))
        Text(
            Logic.daysLabel(item.daysMask) + if (item.active) "" else "  •  hidden from daily routine",
            color = TextDim, fontSize = 13.sp
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(
                checked = item.reminderOn,
                onCheckedChange = onToggleReminder,
                colors = neonSwitchColors()
            )
            Spacer(Modifier.padding(start = 8.dp))
            Text(
                if (item.reminderOn) "Reminder on" else "Reminder off",
                color = if (item.reminderOn) Color.White else TextDim,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = Neon) }
            IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Red) }
        }
    }
}

private fun pickTime(context: android.content.Context, currentMin: Int, onPicked: (Int) -> Unit) {
    TimePickerDialog(
        context,
        { _, hour, minute -> onPicked(hour * 60 + minute) },
        currentMin / 60,
        currentMin % 60,
        false
    ).show()
}

@Composable
private fun EditorDialog(initial: RoutineItem?, onDismiss: () -> Unit, onSave: (RoutineItem) -> Unit) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var message by remember { mutableStateOf(initial?.message ?: "") }
    var messageBn by remember { mutableStateOf(initial?.messageBn ?: "") }
    var start by remember { mutableStateOf(initial?.startMin ?: (8 * 60)) }
    var hasEnd by remember { mutableStateOf(initial == null || initial.endMin >= 0) }
    var end by remember {
        mutableStateOf(
            if (initial != null && initial.endMin >= 0) initial.endMin
            else ((initial?.startMin ?: (8 * 60)) + 60) % 1440
        )
    }
    var mask by remember { mutableStateOf(initial?.daysMask ?: 127) }
    var reminderOn by remember { mutableStateOf(initial?.reminderOn ?: true) }
    var active by remember { mutableStateOf(initial?.active ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(0.94f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = NavyCard)
        ) {
            Column(
                modifier = Modifier.padding(18.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    if (initial == null) "Add routine item" else "Edit routine item",
                    color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = title, onValueChange = { title = it; error = null },
                    label = { Text("Title") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = message, onValueChange = { message = it },
                    label = { Text("Reminder message (also spoken in English)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = messageBn, onValueChange = { messageBn = it },
                    label = { Text("Bengali voice message (optional)") },
                    supportingText = { Text("If empty, English is spoken even when Bengali is selected.") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Start time", color = TextDim, fontSize = 14.sp)
                OutlinedButton(
                    onClick = { pickTime(context, start) { start = it; error = null } },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(Logic.fmtTime(start), fontSize = 18.sp, fontWeight = FontWeight.Bold) }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Has an end time", color = Color.White, modifier = Modifier.weight(1f))
                    Switch(checked = hasEnd, onCheckedChange = { hasEnd = it; error = null }, colors = neonSwitchColors())
                }
                if (hasEnd) {
                    OutlinedButton(
                        onClick = { pickTime(context, end) { end = it; error = null } },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Ends " + Logic.fmtTime(end) + if (end <= start) " (next day)" else "",
                            fontSize = 16.sp, fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text("Repeat on", color = TextDim, fontSize = 14.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    val letters = listOf("M", "T", "W", "T", "F", "S", "S")
                    letters.forEachIndexed { i, letter ->
                        DayDot(letter, selected = ((mask shr i) and 1) == 1) {
                            mask = mask xor (1 shl i)
                            error = null
                        }
                    }
                }
                Text(Logic.daysLabel(mask), color = TextDim, fontSize = 13.sp)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Send reminder", color = Color.White, modifier = Modifier.weight(1f))
                    Switch(checked = reminderOn, onCheckedChange = { reminderOn = it }, colors = neonSwitchColors())
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Show in daily routine", color = Color.White, modifier = Modifier.weight(1f))
                    Switch(checked = active, onCheckedChange = { active = it }, colors = neonSwitchColors())
                }

                error?.let { Text(it, color = Red, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.padding(start = 8.dp))
                    Button(
                        colors = neonButtonColors(),
                        onClick = {
                            val cleanTitle = title.trim()
                            when {
                                cleanTitle.isEmpty() -> error = "Please enter a title."
                                (mask and 127) == 0 -> error = "Select at least one day."
                                hasEnd && end == start -> error = "End time must be different from the start time."
                                else -> onSave(
                                    RoutineItem(
                                        id = initial?.id ?: 0,
                                        title = cleanTitle,
                                        message = message.trim().ifBlank { "It is time for $cleanTitle." },
                                        messageBn = messageBn.trim(),
                                        startMin = start,
                                        endMin = if (hasEnd) end else -1,
                                        daysMask = mask and 127,
                                        reminderOn = reminderOn,
                                        active = active,
                                        createdAt = initial?.createdAt ?: System.currentTimeMillis()
                                    )
                                )
                            }
                        }
                    ) { Text("Save") }
                }
            }
        }
    }
}
