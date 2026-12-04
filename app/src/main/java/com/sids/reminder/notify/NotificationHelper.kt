package com.sids.reminder.notify

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.sids.reminder.MainActivity
import com.sids.reminder.R
import com.sids.reminder.alarm.ActionReceiver
import com.sids.reminder.data.RoutineItem
import com.sids.reminder.logic.Logic

object NotificationHelper {

    const val CHANNEL_ID = "sids_reminders"
    private const val TEST_NOTIFICATION_ID = 999_999

    fun ensureChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Routine reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Start-time reminders for your daily routine"
            enableVibration(true)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(channel)
    }

    /** True when the app is allowed to show notifications (permission + system switch). */
    fun canNotify(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    private fun openAppIntent(context: Context, code: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        return PendingIntent.getActivity(context, code, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private fun actionIntent(
        context: Context,
        id: Long,
        date: String,
        action: String,
        minutes: Int,
        slot: Int
    ): PendingIntent {
        val intent = Intent(context, ActionReceiver::class.java).apply {
            this.action = action
            data = Uri.parse("sidsreminder://action/$action/$id/$minutes")
            putExtra(ActionReceiver.EXTRA_ID, id)
            putExtra(ActionReceiver.EXTRA_DATE, date)
            putExtra(ActionReceiver.EXTRA_MINUTES, minutes)
        }
        return PendingIntent.getBroadcast(
            context,
            (id * 10 + slot).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** Shows (or replaces) the reminder for [item]. One notification id per item = no spam. */
    @SuppressLint("MissingPermission")
    fun showReminder(context: Context, item: RoutineItem, date: String, isSnooze: Boolean) {
        if (!canNotify(context)) return
        ensureChannel(context)

        val title = (if (isSnooze) "Snoozed: " else "") + item.title + " • " + Logic.fmtTime(item.startMin)
        val details = item.message + "\n" + Logic.fmtRange(item)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .setColor(0xFF1EC8FF.toInt())
            .setContentTitle(title)
            .setContentText(item.message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(details))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent(context, (item.id * 10 + 5).toInt()))
            .addAction(0, "Complete", actionIntent(context, item.id, date, ActionReceiver.ACTION_COMPLETE, 0, 1))
            .addAction(0, "Snooze 5 min", actionIntent(context, item.id, date, ActionReceiver.ACTION_SNOOZE, 5, 2))
            .addAction(0, "Snooze 10 min", actionIntent(context, item.id, date, ActionReceiver.ACTION_SNOOZE, 10, 3))

        try {
            NotificationManagerCompat.from(context).notify(item.id.toInt(), builder.build())
        } catch (_: SecurityException) {
            // Permission was revoked at the last moment; nothing else to do.
        }
    }

    /** Returns false when notifications are blocked. */
    @SuppressLint("MissingPermission")
    fun showTest(context: Context): Boolean {
        if (!canNotify(context)) return false
        ensureChannel(context)
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .setColor(0xFF1EC8FF.toInt())
            .setContentTitle("SIDS REMINDER test")
            .setContentText("Notifications are working. Your reminders will look like this.")
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent(context, 999))
        return try {
            NotificationManagerCompat.from(context).notify(TEST_NOTIFICATION_ID, builder.build())
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
