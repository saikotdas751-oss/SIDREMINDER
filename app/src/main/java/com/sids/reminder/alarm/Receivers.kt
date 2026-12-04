package com.sids.reminder.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import com.sids.reminder.data.AppDatabase
import com.sids.reminder.data.Repo
import com.sids.reminder.data.SettingsStore
import com.sids.reminder.notify.NotificationHelper
import com.sids.reminder.voice.Voice
import java.time.LocalDate
import java.time.ZonedDateTime
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

private const val TAG = "SidsReceivers"

/** Fires when a reminder (or snooze) is due. */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ReminderScheduler.ACTION_ALARM) return
        val app = context.applicationContext
        val id = intent.getLongExtra(ReminderScheduler.EXTRA_ID, -1L)
        if (id < 0) return
        val isSnooze = intent.getBooleanExtra(ReminderScheduler.EXTRA_SNOOZE, false)
        val extraDate = intent.getStringExtra(ReminderScheduler.EXTRA_DATE)
        val triggerAt = intent.getLongExtra(ReminderScheduler.EXTRA_AT, 0L)

        val pending = goAsync()
        val finished = AtomicBoolean(false)
        val finish: () -> Unit = {
            if (finished.compareAndSet(false, true)) {
                pending.finish()
            }
        }
        // Safety net: never hold the broadcast open longer than the system allows.
        Handler(Looper.getMainLooper()).postDelayed({ finish() }, 8_000L)

        thread(name = "sids-alarm") {
            try {
                handle(app, id, isSnooze, extraDate, triggerAt, finish)
            } catch (t: Throwable) {
                Log.e(TAG, "Alarm handling failed", t)
                finish()
            }
        }
    }

    private fun handle(
        app: Context,
        id: Long,
        isSnooze: Boolean,
        extraDate: String?,
        triggerAt: Long,
        finish: () -> Unit
    ) {
        val db = AppDatabase.get(app)
        val store = SettingsStore.get(app)
        val item = db.routineDao().get(id)
        if (item == null) {
            ReminderScheduler.cancelItem(app, id)
            finish()
            return
        }

        // 1) Always line up the next regular occurrence first, so one failure never ends the chain.
        if (!isSnooze) {
            ReminderScheduler.scheduleItem(app, item, ReminderScheduler.continueFrom(triggerAt))
        } else {
            store.clearSnooze(id)
        }

        val settings = store.current
        if (!settings.remindersEnabled || !item.active || !item.reminderOn) {
            finish()
            return
        }

        // 2) Skip very late deliveries (e.g. phone was off) instead of spamming old reminders.
        val nowMs = System.currentTimeMillis()
        if (triggerAt > 0 && nowMs - triggerAt > 30 * 60 * 1000L) {
            finish()
            return
        }

        val date = extraDate ?: LocalDate.now().toString()

        // 3) Do not remind about something the user already completed.
        if (db.completionDao().find(id, date) != null) {
            finish()
            return
        }

        NotificationHelper.showReminder(app, item, date, isSnooze)

        // 4) Voice (once per reminder). The notification is already visible if this fails.
        Voice.speakReminder(app, item, date, if (isSnooze) "snooze$triggerAt" else "main", finish)
    }
}

/** Handles the Complete / Snooze buttons shown on the reminder notification. */
class ActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext
        val id = intent.getLongExtra(EXTRA_ID, -1L)
        val date = intent.getStringExtra(EXTRA_DATE) ?: LocalDate.now().toString()
        if (id < 0) return
        val action = intent.action
        val minutes = intent.getIntExtra(EXTRA_MINUTES, 5)

        val pending = goAsync()
        thread(name = "sids-action") {
            try {
                when (action) {
                    ACTION_COMPLETE -> Repo.setCompleted(app, id, date, true)
                    ACTION_SNOOZE -> ReminderScheduler.scheduleSnooze(app, id, date, minutes)
                }
                NotificationManagerCompat.from(app).cancel(id.toInt())
            } catch (t: Throwable) {
                Log.e(TAG, "Notification action failed", t)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_COMPLETE = "com.sids.reminder.action.COMPLETE"
        const val ACTION_SNOOZE = "com.sids.reminder.action.SNOOZE"
        const val EXTRA_ID = "routine_id"
        const val EXTRA_DATE = "occurrence_date"
        const val EXTRA_MINUTES = "minutes"
    }
}

/** Boot, app update, time-zone, clock/date change and exact-alarm permission changes. */
class SystemEventReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext
        val pending = goAsync()
        thread(name = "sids-system-event") {
            try {
                NotificationHelper.ensureChannel(app)
                ReminderScheduler.rescheduleAll(app)
                Log.i(TAG, "Rescheduled after ${intent.action} at ${ZonedDateTime.now()}")
            } catch (t: Throwable) {
                Log.e(TAG, "Reschedule failed", t)
            } finally {
                pending.finish()
            }
        }
    }
}
