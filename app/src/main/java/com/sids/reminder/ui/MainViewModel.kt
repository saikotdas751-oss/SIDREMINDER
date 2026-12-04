package com.sids.reminder.ui

import android.app.Application
import android.os.Build
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sids.reminder.alarm.ReminderScheduler
import com.sids.reminder.data.AppDatabase
import com.sids.reminder.data.AppSettings
import com.sids.reminder.data.Completion
import com.sids.reminder.data.Repo
import com.sids.reminder.data.RoutineItem
import com.sids.reminder.data.SettingsStore
import com.sids.reminder.notify.NotificationHelper
import com.sids.reminder.voice.Voice
import com.sids.reminder.voice.VoiceSpeaker
import com.sids.reminder.voice.VoiceStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class Perms(val notifications: Boolean, val exactRequired: Boolean, val exactAllowed: Boolean)

class MainViewModel(private val app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.get(app)
    private val store = SettingsStore.get(app)

    val settings: StateFlow<AppSettings> = store.flow

    val routine: StateFlow<List<RoutineItem>> =
        db.routineDao().observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val completions: StateFlow<List<Completion>> =
        db.completionDao().observeSince(LocalDate.now().minusDays(45).toString())
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val totalCompleted: StateFlow<Int> =
        db.completionDao().observeTotal().stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private val _perms = MutableStateFlow(readPerms())
    val perms: StateFlow<Perms> = _perms

    private val _voiceStatus = MutableStateFlow<VoiceStatus?>(null)
    val voiceStatus: StateFlow<VoiceStatus?> = _voiceStatus

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages

    init {
        io {
            Repo.ensureSeeded(app)
            ReminderScheduler.rescheduleAll(app)
        }
    }

    private fun io(block: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                block()
            } catch (t: Throwable) {
                Log.e("MainViewModel", "Background work failed", t)
            }
        }
    }

    fun say(message: String) {
        _messages.tryEmit(message)
    }

    private fun readPerms() = Perms(
        notifications = NotificationHelper.canNotify(app),
        exactRequired = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
        exactAllowed = ReminderScheduler.canScheduleExact(app)
    )

    fun onResume() {
        _perms.value = readPerms()
        // Cheap and safe: identical alarms replace each other. Also picks up newly granted exact alarms.
        io { ReminderScheduler.rescheduleAll(app) }
    }

    fun refreshPerms() {
        _perms.value = readPerms()
    }

    fun checkVoice() {
        VoiceSpeaker.probe(app) { _voiceStatus.value = it }
    }

    // ---------- Settings ----------

    fun setRemindersEnabled(enabled: Boolean) {
        store.update { it.copy(remindersEnabled = enabled) }
        io {
            if (enabled) ReminderScheduler.rescheduleAll(app) else ReminderScheduler.cancelAll(app)
        }
    }

    fun setVoiceEnabled(enabled: Boolean) = store.update { it.copy(voiceEnabled = enabled) }
    fun setLanguage(language: String) = store.update { it.copy(language = language) }
    fun setSnoozeMin(minutes: Int) = store.update { it.copy(snoozeMin = minutes) }
    fun setSpeechRate(rate: Float) = store.update { it.copy(speechRate = rate) }
    fun setVolume(volume: Float) = store.update { it.copy(volume = volume) }

    // ---------- Tasks ----------

    fun setDone(routineId: Long, date: String, done: Boolean) = io {
        Repo.setCompleted(app, routineId, date, done)
    }

    fun snoozeInApp(routineId: Long, date: String) {
        val minutes = store.current.snoozeMin
        io { ReminderScheduler.scheduleSnooze(app, routineId, date, minutes) }
        say("Snoozed. You will be reminded in $minutes minutes.")
    }

    // ---------- Routine editing ----------

    fun saveItem(item: RoutineItem) = io {
        val dao = db.routineDao()
        val id = dao.upsert(item)
        val saved = dao.get(id) ?: return@io
        ReminderScheduler.scheduleItem(app, saved)
    }

    fun setReminderOn(item: RoutineItem, on: Boolean) = saveItem(item.copy(reminderOn = on))

    fun deleteItem(id: Long) = io { Repo.deleteItem(app, id) }

    fun restoreDefaults() {
        io { Repo.restoreDefaults(app) }
        say("Default routine restored.")
    }

    // ---------- Tests ----------

    fun testNotification() {
        if (NotificationHelper.showTest(app)) {
            say("Test notification sent.")
        } else {
            say("Notifications are blocked. Allow them first, then try again.")
        }
    }

    fun testVoice() {
        val s = store.current
        if (!s.voiceEnabled) {
            say("Voice reminders are switched off. Turn them on first.")
            return
        }
        val candidates = Voice.candidates(
            s.language,
            english = "This is a test of your voice reminder. It is time for your study session. Start now.",
            bengali = "এটি তোমার ভয়েস রিমাইন্ডারের পরীক্ষা। এখন তোমার পড়ার সময়। মনোযোগ দিয়ে পড়া শুরু করো।"
        )
        VoiceSpeaker.speak(app, candidates, s.speechRate, s.volume, "test-${System.nanoTime()}") { used ->
            when {
                used == null -> say("No voice could be played. Check your phone's text-to-speech settings and volume.")
                s.language == "bn" && used.locale.language != "bn" ->
                    say("Bengali voice is not installed, so English was used.")
                else -> say("Voice test played.")
            }
        }
    }
}
