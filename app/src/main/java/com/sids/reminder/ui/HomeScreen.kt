package com.sids.reminder.ui

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sids.reminder.data.RoutineItem
import com.sids.reminder.logic.Logic
import com.sids.reminder.logic.MotivationBank
import com.sids.reminder.logic.TaskStatus
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val clockFormat = DateTimeFormatter.ofPattern("hh:mm:ss a", Locale.ENGLISH)
private val dateFormat = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH)
private val weekdayFormat = DateTimeFormatter.ofPattern("EEEE", Locale.ENGLISH)

private data class TaskEntry(val item: RoutineItem, val date: LocalDate, val status: TaskStatus, val note: String?)

@Composable
fun HomeScreen(vm: MainViewModel, actions: DeviceActions, modifier: Modifier = Modifier) {
    val routine by vm.routine.collectAsState()
    val completions by vm.completions.collectAsState()
    val settings by vm.settings.collectAsState()
    val perms by vm.perms.collectAsState()

    var now by remember { mutableStateOf(ZonedDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = ZonedDateTime.now()
            delay(1000L - (System.currentTimeMillis() % 1000L) + 5L)
        }
    }

    val today = now.toLocalDate()
    val yesterday = today.minusDays(1)
    val doneSet = remember(completions) { completions.map { it.routineId to it.date }.toSet() }

    val todayEntries = routine
        .filter { it.active && Logic.occursOn(it, today) }
        .sortedWith(compareBy({ it.startMin }, { it.id }))
        .map { item ->
            TaskEntry(
                item, today,
                Logic.statusOf(item, today, (item.id to today.toString()) in doneSet, now),
                null
            )
        }

    // A session that started yesterday and runs past midnight (e.g. 10:00 PM - 12:30 AM).
    val carryOver = routine
        .filter {
            it.active && Logic.crossesMidnight(it) && Logic.occursOn(it, yesterday) &&
                Logic.endOf(it, yesterday).isAfter(now) &&
                (it.id to yesterday.toString()) !in doneSet
        }
        .map {
            TaskEntry(
                it, yesterday,
                Logic.statusOf(it, yesterday, false, now),
                "Started last night, ends after midnight (not counted in today's total)"
            )
        }

    val counted = todayEntries.filter { it.status != TaskStatus.NOT_TRACKED }
    val completedCount = counted.count { it.status == TaskStatus.COMPLETED }
    val missedCount = counted.count { it.status == TaskStatus.MISSED }
    val pendingCount = counted.size - completedCount - missedCount
    val progress = if (counted.isEmpty()) 0f else completedCount.toFloat() / counted.size

    val next = if (settings.remindersEnabled) {
        routine
            .filter { it.active && it.reminderOn }
            .mapNotNull { item -> Logic.nextOccurrence(item, now)?.let { item to it } }
            .minByOrNull { it.second }
    } else null

    val (weekNumber, motivation) = MotivationBank.forDate(
        runCatching { LocalDate.parse(settings.firstUse) }.getOrDefault(today), today
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ---- Header: name, date, weekday, live clock ----
        item {
            Column {
                Text("SIDS REMINDER", color = Neon, fontSize = 15.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                Spacer(Modifier.height(4.dp))
                Text(now.format(clockFormat), color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Bold)
                Text(
                    now.format(weekdayFormat) + ", " + now.format(dateFormat),
                    color = TextDim, fontSize = 16.sp
                )
            }
        }

        // ---- Permission banners ----
        if (!perms.notifications) {
            item {
                SidCard(borderColor = Red) {
                    Text("Notifications are off", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Reminders cannot appear on your screen until you allow notifications.",
                        color = TextDim
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = actions.requestNotifications, colors = redButtonColors()) {
                        Text("Allow notifications")
                    }
                }
            }
        }
        if (perms.exactRequired && !perms.exactAllowed && settings.remindersEnabled) {
            item {
                SidCard(borderColor = Red) {
                    Text("Exact alarms are not allowed", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Reminders still work, but Android may deliver them a few minutes late. " +
                            "Allow exact alarms for on-time reminders.",
                        color = TextDim
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = actions.openExactAlarmSettings, colors = redButtonColors()) {
                        Text("Allow exact alarms")
                    }
                }
            }
        }

        // ---- Next reminder + countdown ----
        item {
            SidCard(glow = true) {
                Text("NEXT REMINDER", color = TextDim, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(6.dp))
                if (!settings.remindersEnabled) {
                    Text("Reminders are turned off", color = Red, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Turn them on below to get your routine alerts.", color = TextDim)
                } else if (next == null) {
                    Text("No upcoming reminder", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Add or enable a routine item with reminders on.", color = TextDim)
                } else {
                    val (item, at) = next
                    val seconds = Duration.between(now, at).seconds
                    Text(item.title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(
                        (if (at.toLocalDate() == today) "Today" else if (at.toLocalDate() == today.plusDays(1)) "Tomorrow" else at.format(weekdayFormat)) +
                            " at " + Logic.fmtTime(item.startMin),
                        color = Neon, fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("in " + Logic.countdown(seconds), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // ---- Reminders on/off ----
        item {
            Button(
                onClick = {
                    val enable = !settings.remindersEnabled
                    vm.setRemindersEnabled(enable)
                    if (enable && !perms.notifications) actions.requestNotifications()
                },
                colors = if (settings.remindersEnabled) neonButtonColors() else redButtonColors(),
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    if (settings.remindersEnabled) "Reminders ON  •  tap to turn off" else "Reminders OFF  •  tap to turn on",
                    fontSize = 16.sp, fontWeight = FontWeight.Bold
                )
            }
        }

        // ---- Today's progress ----
        item {
            SidCard {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("TODAY'S PROGRESS", color = TextDim, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
                        Text(
                            "$completedCount of ${counted.size} tasks completed",
                            color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        if (counted.isEmpty()) "–" else "${(progress * 100).toInt()}%",
                        color = Neon, fontSize = 28.sp, fontWeight = FontWeight.Black
                    )
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)),
                    color = Neon,
                    trackColor = NavyTrack
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    Text("Completed $completedCount", color = Neon, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Pending $pendingCount", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Missed $missedCount", color = Red, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // ---- Carry-over from last night ----
        if (carryOver.isNotEmpty()) {
            item { SectionTitle("Still running from last night") }
            items(carryOver, key = { "carry-${it.item.id}" }) { entry ->
                TaskRowCard(
                    item = entry.item, status = entry.status, snoozeMin = settings.snoozeMin, note = entry.note,
                    onComplete = { vm.setDone(entry.item.id, entry.date.toString(), true) },
                    onUndo = { vm.setDone(entry.item.id, entry.date.toString(), false) },
                    onSnooze = { vm.snoozeInApp(entry.item.id, entry.date.toString()) }
                )
            }
        }

        // ---- Today's routine ----
        item { SectionTitle("Today's routine") }
        if (todayEntries.isEmpty()) {
            item {
                SidCard {
                    Text("Nothing is scheduled for today. Add tasks in the Routine tab.", color = TextDim)
                }
            }
        }
        items(todayEntries, key = { "today-${it.item.id}" }) { entry ->
            TaskRowCard(
                item = entry.item, status = entry.status, snoozeMin = settings.snoozeMin, note = entry.note,
                onComplete = { vm.setDone(entry.item.id, entry.date.toString(), true) },
                onUndo = { vm.setDone(entry.item.id, entry.date.toString(), false) },
                onSnooze = { vm.snoozeInApp(entry.item.id, entry.date.toString()) }
            )
        }

        // ---- Weekly motivation ----
        item {
            SidCard {
                Text(
                    "MOTIVATION  •  WEEK $weekNumber OF ${MotivationBank.WEEKS}",
                    color = TextDim, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(motivation.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(motivation.message, color = Color.White, fontSize = 16.sp)
                Spacer(Modifier.height(10.dp))
                Text("Daily challenge", color = Neon, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(motivation.challenge, color = Color.White, fontSize = 15.sp)
                Spacer(Modifier.height(8.dp))
                Text("Action", color = Red, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(motivation.action, color = Color.White, fontSize = 15.sp)
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}
