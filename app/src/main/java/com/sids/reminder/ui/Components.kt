package com.sids.reminder.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sids.reminder.data.RoutineItem
import com.sids.reminder.logic.Logic
import com.sids.reminder.logic.TaskStatus

@Composable
fun SidCard(
    modifier: Modifier = Modifier,
    glow: Boolean = false,
    borderColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard),
        border = BorderStroke(
            if (glow || borderColor != null) 1.5.dp else 1.dp,
            borderColor ?: if (glow) Neon.copy(alpha = 0.7f) else Neon.copy(alpha = 0.18f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = Color.White,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier
    )
}

@Composable
fun StatusChip(status: TaskStatus) {
    val (label, bg, fg) = when (status) {
        TaskStatus.COMPLETED -> Triple("Completed", Neon.copy(alpha = 0.18f), Neon)
        TaskStatus.MISSED -> Triple("Missed", Red.copy(alpha = 0.2f), Red)
        TaskStatus.ACTIVE -> Triple("Now", Neon, Navy)
        TaskStatus.UPCOMING -> Triple("Pending", NavyTrack, Color.White)
        TaskStatus.NOT_TRACKED -> Triple("Before setup", NavyTrack, TextDim)
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(label, color = fg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun neonButtonColors() = ButtonDefaults.buttonColors(containerColor = Neon, contentColor = Navy)

@Composable
fun redButtonColors() = ButtonDefaults.buttonColors(containerColor = Red, contentColor = Color.White)

@Composable
fun neonSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = Navy,
    checkedTrackColor = Neon,
    uncheckedThumbColor = TextDim,
    uncheckedTrackColor = NavyTrack,
    uncheckedBorderColor = TextDim
)

/** Round day-of-week button used by the routine editor. */
@Composable
fun DayDot(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(if (selected) Neon else NavyTrack)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (selected) Navy else Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/** One task of a day, with manual complete / undo / snooze controls. */
@Composable
fun TaskRowCard(
    item: RoutineItem,
    status: TaskStatus,
    snoozeMin: Int,
    note: String? = null,
    onComplete: () -> Unit,
    onUndo: () -> Unit,
    onSnooze: () -> Unit
) {
    SidCard(glow = status == TaskStatus.ACTIVE) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(Logic.fmtRange(item), color = Neon, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(item.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (note != null) {
                    Text(note, color = TextDim, fontSize = 13.sp)
                }
            }
            StatusChip(status)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (status == TaskStatus.COMPLETED) {
                OutlinedButton(onClick = onUndo) { Text("Undo") }
            } else {
                Button(onClick = onComplete, colors = neonButtonColors()) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Mark complete", fontSize = 14.sp)
                }
                if (status == TaskStatus.ACTIVE || status == TaskStatus.UPCOMING) {
                    OutlinedButton(onClick = onSnooze) { Text("Snooze ${snoozeMin}m", fontSize = 14.sp) }
                }
            }
        }
    }
}
