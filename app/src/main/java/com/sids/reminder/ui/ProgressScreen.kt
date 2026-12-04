package com.sids.reminder.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sids.reminder.logic.DayStat
import com.sids.reminder.logic.Logic
import kotlinx.coroutines.delay
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dayLabel = DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH)

@Composable
fun ProgressScreen(vm: MainViewModel, modifier: Modifier = Modifier) {
    val routine by vm.routine.collectAsState()
    val completions by vm.completions.collectAsState()
    val total by vm.totalCompleted.collectAsState()

    var now by remember { mutableStateOf(ZonedDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = ZonedDateTime.now()
            delay(30_000L)
        }
    }

    val doneSet = remember(completions) { completions.map { it.routineId to it.date }.toSet() }
    val today = now.toLocalDate()
    val days: List<DayStat> = (6 downTo 0).map { back ->
        Logic.dayStat(routine, doneSet, today.minusDays(back.toLong()), now)
    }
    val todayStat = days.last()
    val pastDays = days.dropLast(1).filter { it.tracked > 0 }
    val pastTracked = pastDays.sumOf { it.tracked }
    val pastDone = pastDays.sumOf { it.done }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SectionTitle("Progress") }

        // ---- Today ----
        item {
            SidCard(glow = true) {
                Text("TODAY", color = TextDim, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
                val pct = todayStat.percent
                Text(
                    if (pct == null) "No tracked tasks yet" else "$pct% complete",
                    color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (pct ?: 0) / 100f },
                    modifier = Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(7.dp)),
                    color = Neon,
                    trackColor = NavyTrack
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    Text("Completed ${todayStat.done}", color = Neon, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Pending ${todayStat.pending}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Missed ${todayStat.missed}", color = Red, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Today is still in progress, so pending tasks are not counted as missed.",
                    color = TextDim, fontSize = 13.sp
                )
            }
        }

        // ---- Statistics ----
        item {
            SidCard {
                Text("STATISTICS", color = TextDim, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                StatLine("Tasks completed (all time)", total.toString())
                StatLine(
                    "Finished days in the last week",
                    if (pastTracked == 0) "Not enough data yet" else "$pastDone of $pastTracked tasks (${pastDone * 100 / pastTracked}%)"
                )
                StatLine("Missed today so far", todayStat.missed.toString())
            }
        }

        // ---- Weekly overview ----
        item {
            SidCard {
                Text("LAST 7 DAYS", color = TextDim, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(10.dp))
                days.forEach { stat ->
                    DayRow(stat, isToday = stat.date == today)
                    Spacer(Modifier.height(10.dp))
                }
                Text(
                    "Percentages use your current routine and only count tasks that existed at the time. " +
                        "Days before you started show \"No data\".",
                    color = TextDim, fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextDim, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Text(value, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DayRow(stat: DayStat, isToday: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            (if (isToday) "Today" else stat.date.format(dayLabel)),
            color = if (isToday) Neon else Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(92.dp)
        )
        if (stat.tracked == 0) {
            Text("No data", color = TextDim, fontSize = 14.sp)
        } else {
            LinearProgressIndicator(
                progress = { stat.done.toFloat() / stat.tracked },
                modifier = Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = Neon,
                trackColor = NavyTrack
            )
            Text(
                "${stat.done}/${stat.tracked}",
                color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.width(56.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.End
            )
        }
    }
}
