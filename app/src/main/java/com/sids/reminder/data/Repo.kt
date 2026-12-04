package com.sids.reminder.data

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import com.sids.reminder.alarm.ReminderScheduler

/** Blocking helpers. Call from a background thread only. */
object Repo {

    @Synchronized
    fun ensureSeeded(context: Context) {
        val store = SettingsStore.get(context)
        if (store.seeded) return
        val dao = AppDatabase.get(context).routineDao()
        if (dao.count() == 0) dao.upsertAll(Defaults.routine())
        store.seeded = true
    }

    /** Mark an occurrence done / not done. Never called automatically. */
    fun setCompleted(context: Context, routineId: Long, date: String, done: Boolean) {
        val dao = AppDatabase.get(context).completionDao()
        if (done) {
            dao.insert(Completion(routineId, date, System.currentTimeMillis()))
            ReminderScheduler.cancelSnooze(context, routineId)
            NotificationManagerCompat.from(context).cancel(routineId.toInt())
        } else {
            dao.remove(routineId, date)
        }
    }

    fun deleteItem(context: Context, routineId: Long) {
        val db = AppDatabase.get(context)
        ReminderScheduler.cancelItem(context, routineId)
        NotificationManagerCompat.from(context).cancel(routineId.toInt())
        db.routineDao().delete(routineId)
        db.completionDao().removeAllFor(routineId)
    }

    /** Replace the routine with the default one. Progress history of default items is kept. */
    fun restoreDefaults(context: Context) {
        val db = AppDatabase.get(context)
        val old = db.routineDao().getAll()
        old.forEach {
            ReminderScheduler.cancelItem(context, it.id)
            NotificationManagerCompat.from(context).cancel(it.id.toInt())
        }
        val createdById = old.associate { it.id to it.createdAt }
        val defaults = Defaults.routine().map { d ->
            createdById[d.id]?.let { d.copy(createdAt = it) } ?: d
        }
        db.runInTransaction(Runnable {
            db.routineDao().deleteNotIn(defaults.map { it.id })
            db.routineDao().upsertAll(defaults)
            db.completionDao().removeOrphans()
        })
        ReminderScheduler.rescheduleAll(context)
    }
}
