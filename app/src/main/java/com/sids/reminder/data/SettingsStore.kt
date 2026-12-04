package com.sids.reminder.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

data class AppSettings(
    val remindersEnabled: Boolean = true,
    val voiceEnabled: Boolean = true,
    /** "bn" or "en" */
    val language: String = "bn",
    val snoozeMin: Int = 5,
    val speechRate: Float = 1.0f,
    val volume: Float = 1.0f,
    /** yyyy-MM-dd of the first launch; used to start the 8-week motivation cycle. */
    val firstUse: String = LocalDate.now().toString()
)

/**
 * Small persistent store (SharedPreferences) so broadcast receivers can read settings
 * synchronously, plus a StateFlow for the UI.
 */
class SettingsStore private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("sids_settings", Context.MODE_PRIVATE)

    private val state = MutableStateFlow(load())
    val flow: StateFlow<AppSettings> get() = state
    val current: AppSettings get() = state.value

    private fun load(): AppSettings {
        var first = prefs.getString("firstUse", "") ?: ""
        if (first.isBlank()) {
            first = LocalDate.now().toString()
            prefs.edit().putString("firstUse", first).apply()
        }
        return AppSettings(
            remindersEnabled = prefs.getBoolean("remindersEnabled", true),
            voiceEnabled = prefs.getBoolean("voiceEnabled", true),
            language = prefs.getString("language", "bn") ?: "bn",
            snoozeMin = prefs.getInt("snoozeMin", 5),
            speechRate = prefs.getFloat("speechRate", 1.0f),
            volume = prefs.getFloat("volume", 1.0f),
            firstUse = first
        )
    }

    @Synchronized
    fun update(change: (AppSettings) -> AppSettings) {
        val next = change(state.value)
        prefs.edit()
            .putBoolean("remindersEnabled", next.remindersEnabled)
            .putBoolean("voiceEnabled", next.voiceEnabled)
            .putString("language", next.language)
            .putInt("snoozeMin", next.snoozeMin)
            .putFloat("speechRate", next.speechRate)
            .putFloat("volume", next.volume)
            .apply()
        state.value = next
    }

    var seeded: Boolean
        get() = prefs.getBoolean("seeded", false)
        set(value) {
            prefs.edit().putBoolean("seeded", value).apply()
        }

    // ---- Snooze persistence (so a pending snooze survives a reboot) ----

    @Synchronized
    fun saveSnooze(routineId: Long, date: String, triggerAt: Long) {
        prefs.edit().putString("snooze_$routineId", "$date|$triggerAt").apply()
    }

    fun loadSnooze(routineId: Long): Pair<String, Long>? {
        val raw = prefs.getString("snooze_$routineId", null) ?: return null
        val parts = raw.split("|")
        if (parts.size != 2) return null
        val at = parts[1].toLongOrNull() ?: return null
        return parts[0] to at
    }

    @Synchronized
    fun clearSnooze(routineId: Long) {
        prefs.edit().remove("snooze_$routineId").apply()
    }

    // ---- "Never speak the same reminder twice" ----

    /** Returns true if [key] has not been spoken yet for this routine item (and records it). */
    @Synchronized
    fun markSpoken(routineId: Long, key: String): Boolean {
        if (prefs.getString("spoken_$routineId", null) == key) return false
        prefs.edit().putString("spoken_$routineId", key).apply()
        return true
    }

    companion object {
        @Volatile
        private var instance: SettingsStore? = null

        fun get(context: Context): SettingsStore =
            instance ?: synchronized(this) {
                instance ?: SettingsStore(context.applicationContext).also { instance = it }
            }
    }
}
