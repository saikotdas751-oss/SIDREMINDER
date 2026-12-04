package com.sids.reminder.logic

import com.sids.reminder.data.RoutineItem
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

enum class TaskStatus { COMPLETED, MISSED, ACTIVE, UPCOMING, NOT_TRACKED }

data class DayStat(
    val date: LocalDate,
    /** Tasks that count for statistics on this day. */
    val tracked: Int,
    val done: Int,
    val missed: Int,
    val pending: Int
) {
    val percent: Int? get() = if (tracked == 0) null else (done * 100) / tracked
}

object Logic {

    /** Items without an end time are treated as "missed" this long after their start. */
    const val POINT_TASK_MINUTES = 30

    val DAY_NAMES = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    fun occursOn(item: RoutineItem, date: LocalDate): Boolean =
        ((item.daysMask shr (date.dayOfWeek.value - 1)) and 1) == 1

    fun startOf(item: RoutineItem, date: LocalDate, zone: ZoneId = ZoneId.systemDefault()): ZonedDateTime =
        date.atTime(item.startMin / 60, item.startMin % 60).atZone(zone)

    fun durationMinutes(item: RoutineItem): Int {
        if (item.endMin < 0) return POINT_TASK_MINUTES
        val d = (item.endMin - item.startMin + 1440) % 1440
        return if (d == 0) 1440 else d
    }

    /** End of the occurrence that STARTED on [date]. Handles sessions that finish after midnight. */
    fun endOf(item: RoutineItem, date: LocalDate, zone: ZoneId = ZoneId.systemDefault()): ZonedDateTime =
        startOf(item, date, zone).plusMinutes(durationMinutes(item).toLong())

    fun crossesMidnight(item: RoutineItem): Boolean = item.endMin >= 0 && item.endMin <= item.startMin

    /** First start time strictly after [after], looking up to a week ahead. Null if no weekday is selected. */
    fun nextOccurrence(item: RoutineItem, after: ZonedDateTime): ZonedDateTime? {
        if ((item.daysMask and 127) == 0) return null
        val firstDate = after.toLocalDate()
        for (i in 0..7) {
            val date = firstDate.plusDays(i.toLong())
            if (!occursOn(item, date)) continue
            val start = startOf(item, date, after.zone)
            if (start.isAfter(after)) return start
        }
        return null
    }

    fun statusOf(item: RoutineItem, date: LocalDate, done: Boolean, now: ZonedDateTime): TaskStatus {
        if (done) return TaskStatus.COMPLETED
        val start = startOf(item, date)
        // Occurrences that began before the item existed are not counted against the user.
        if (start.toInstant().toEpochMilli() < item.createdAt) return TaskStatus.NOT_TRACKED
        return when {
            now.isBefore(start) -> TaskStatus.UPCOMING
            now.isBefore(endOf(item, date)) -> TaskStatus.ACTIVE
            else -> TaskStatus.MISSED
        }
    }

    fun dayStat(
        routine: List<RoutineItem>,
        doneSet: Set<Pair<Long, String>>,
        date: LocalDate,
        now: ZonedDateTime
    ): DayStat {
        var tracked = 0
        var done = 0
        var missed = 0
        var pending = 0
        for (item in routine) {
            if (!item.active || !occursOn(item, date)) continue
            when (statusOf(item, date, (item.id to date.toString()) in doneSet, now)) {
                TaskStatus.COMPLETED -> { tracked++; done++ }
                TaskStatus.MISSED -> { tracked++; missed++ }
                TaskStatus.ACTIVE, TaskStatus.UPCOMING -> { tracked++; pending++ }
                TaskStatus.NOT_TRACKED -> Unit
            }
        }
        return DayStat(date, tracked, done, missed, pending)
    }

    // ---------- Formatting ----------

    fun fmtTime(minutes: Int): String {
        val m = ((minutes % 1440) + 1440) % 1440
        val h = m / 60
        val suffix = if (h < 12) "AM" else "PM"
        val h12 = if (h % 12 == 0) 12 else h % 12
        return String.format(Locale.ENGLISH, "%02d:%02d %s", h12, m % 60, suffix)
    }

    fun fmtRange(item: RoutineItem): String =
        if (item.endMin < 0) fmtTime(item.startMin)
        else fmtTime(item.startMin) + " – " + fmtTime(item.endMin) +
            (if (crossesMidnight(item)) " (next day)" else "")

    fun daysLabel(mask: Int): String {
        val m = mask and 127
        return when (m) {
            127 -> "Every day"
            0 -> "No days selected"
            31 -> "Mon–Fri"
            96 -> "Sat–Sun"
            else -> DAY_NAMES.filterIndexed { i, _ -> ((m shr i) and 1) == 1 }.joinToString(", ")
        }
    }

    fun countdown(totalSeconds: Long): String {
        val s = if (totalSeconds < 0) 0 else totalSeconds
        val h = s / 3600
        val m = (s % 3600) / 60
        val sec = s % 60
        return when {
            h > 0 -> "${h}h ${m}m ${sec}s"
            m > 0 -> "${m}m ${sec}s"
            else -> "${sec}s"
        }
    }
}
