package com.sids.reminder.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import com.sids.reminder.data.AppDatabase
import com.sids.reminder.data.Repo
import com.sids.reminder.data.RoutineItem
import com.sids.reminder.data.SettingsStore
import com.sids.reminder.logic.Logic
import java.time.Instant
import java.time.ZonedDateTime

/**
 * Schedules ONE alarm per routine item (always the next occurrence) plus optional snooze alarms.
 * When an alarm fires, AlarmReceiver schedules the following occurrence. Because the PendingIntent
 * for an item is always identical (same request code, action and data), scheduling it again
 * replaces the old alarm, so duplicates cannot pile up.
 *
 * Request codes: id*10 + 0 = main alarm, id*10 + 4 = snooze alarm.
 * (Notification buttons use id*10 + 1/2/3 and the "open app" tap uses id*10 + 5.)
 */
object ReminderScheduler {

    const val ACTION_ALARM = "com.sids.reminder.action.ALARM"
    const val EXTRA_ID = "routine_id"
    const val EXTRA_DATE = "occurrence_date"
    const val EXTRA_AT = "trigger_at"
    const val EXTRA_SNOOZE = "is_snooze"

    private const val TAG = "ReminderScheduler"

    private fun alarmManager(context: Context): AlarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    /** Android 12+ requires the user to allow exact alarms. Android 11 does not. */
    fun canScheduleExact(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager(context).canScheduleExactAlarms()

    private fun pendingIntent(
        context: Context,
        id: Long,
        snooze: Boolean,
        date: String,
        triggerAt: Long,
        flags: Int
    ): PendingIntent? {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_ALARM
            data = Uri.parse("sidsreminder://alarm/${if (snooze) "snooze" else "main"}/$id")
            putExtra(EXTRA_ID, id)
            putExtra(EXTRA_DATE, date)
            putExtra(EXTRA_AT, triggerAt)
            putExtra(EXTRA_SNOOZE, snooze)
        }
        val code = (id * 10 + (if (snooze) 4 else 0)).toInt()
        return PendingIntent.getBroadcast(context, code, intent, flags or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun setAlarm(context: Context, triggerAt: Long, pi: PendingIntent) {
        val am = alarmManager(context)
        try {
            if (canScheduleExact(context)) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                // Fallback: Android may delay this by several minutes, especially in Doze mode.
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        } catch (e: SecurityException) {
            Log.w(TAG, "Exact alarm refused, using inexact alarm", e)
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    private fun cancelPi(context: Context, id: Long, snooze: Boolean) {
        val pi = pendingIntent(
            context, id, snooze, "", 0L,
            PendingIntent.FLAG_NO_CREATE
        ) ?: return
        alarmManager(context).cancel(pi)
        pi.cancel()
    }

    /** Schedule (or clear) the next regular alarm for [item]. */
    fun scheduleItem(context: Context, item: RoutineItem, from: ZonedDateTime = ZonedDateTime.now()) {
        val app = context.applicationContext
        val settings = SettingsStore.get(app).current
        if (!settings.remindersEnabled || !item.active || !item.reminderOn) {
            cancelPi(app, item.id, snooze = false)
            return
        }
        val next = Logic.nextOccurrence(item, from)
        if (next == null) {
            cancelPi(app, item.id, snooze = false)
            return
        }
        val at = next.toInstant().toEpochMilli()
        val pi = pendingIntent(
            app, item.id, false, next.toLocalDate().toString(), at,
            PendingIntent.FLAG_UPDATE_CURRENT
        ) ?: return
        setAlarm(app, at, pi)
    }

    /** Schedule a real, separate alarm [minutes] from now. */
    fun scheduleSnooze(context: Context, routineId: Long, date: String, minutes: Int) {
        val app = context.applicationContext
        val at = System.currentTimeMillis() + minutes * 60_000L
        SettingsStore.get(app).saveSnooze(routineId, date, at)
        val pi = pendingIntent(app, routineId, true, date, at, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        setAlarm(app, at, pi)
    }

    fun cancelSnooze(context: Context, routineId: Long) {
        val app = context.applicationContext
        SettingsStore.get(app).clearSnooze(routineId)
        cancelPi(app, routineId, snooze = true)
    }

    fun cancelItem(context: Context, routineId: Long) {
        val app = context.applicationContext
        cancelPi(app, routineId, snooze = false)
        cancelSnooze(app, routineId)
    }

    /**
     * Rebuild every alarm from the database. Safe to call any time (app start, boot, update,
     * time-zone or clock change, permission change): identical alarms simply replace each other.
     * Blocking: call from a background thread.
     */
    @Synchronized
    fun rescheduleAll(context: Context) {
        val app = context.applicationContext
        Repo.ensureSeeded(app)
        val store = SettingsStore.get(app)
        val items = AppDatabase.get(app).routineDao().getAll()
        val now = ZonedDateTime.now()
        val nowMs = now.toInstant().toEpochMilli()
        val completionDao = AppDatabase.get(app).completionDao()

        for (item in items) {
            scheduleItem(app, item, now)

            // Restore a pending snooze (e.g. after a reboot), if it is still in the future.
            val saved = store.loadSnooze(item.id)
            if (saved != null) {
                val (date, at) = saved
                val stillWanted = store.current.remindersEnabled && item.active && item.reminderOn &&
                    at > nowMs && completionDao.find(item.id, date) == null
                if (stillWanted) {
                    val pi = pendingIntent(app, item.id, true, date, at, PendingIntent.FLAG_UPDATE_CURRENT)
                    if (pi != null) setAlarm(app, at, pi)
                } else {
                    cancelSnooze(app, item.id)
                }
            }
        }
    }

    /** Cancel every alarm (used when the master switch is turned off). Blocking. */
    @Synchronized
    fun cancelAll(context: Context) {
        val app = context.applicationContext
        AppDatabase.get(app).routineDao().getAll().forEach { cancelItem(app, it.id) }
    }

    /** Helper used by the receiver to compute where to continue scheduling from. */
    fun continueFrom(triggerAt: Long): ZonedDateTime {
        val now = ZonedDateTime.now()
        if (triggerAt <= 0L) return now.plusSeconds(1)
        val base = ZonedDateTime.ofInstant(Instant.ofEpochMilli(triggerAt), now.zone)
        return (if (base.isAfter(now)) base else now).plusSeconds(1)
    }
}
