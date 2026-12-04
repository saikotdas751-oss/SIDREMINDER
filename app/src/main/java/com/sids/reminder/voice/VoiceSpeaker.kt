package com.sids.reminder.voice

import android.content.Context
import android.media.AudioAttributes
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.sids.reminder.data.RoutineItem
import com.sids.reminder.data.SettingsStore
import java.util.Locale

data class VoiceStatus(val engineOk: Boolean, val bengali: Boolean, val english: Boolean)

/**
 * Speaks one request at a time through a shared TextToSpeech engine. Each request carries a list
 * of candidate (text, locale) pairs; the first locale the engine really supports is used, so a
 * missing Bengali voice falls back to English instead of crashing or staying silent.
 */
object VoiceSpeaker {

    class Utterance(val text: String, val locale: Locale)

    private class Request(
        val id: String,
        val candidates: List<Utterance>,
        val rate: Float,
        val volume: Float,
        val onFinished: (Utterance?) -> Unit
    )

    private const val TAG = "VoiceSpeaker"
    private val main = Handler(Looper.getMainLooper())

    // Everything below is touched on the main thread only.
    private val queue = ArrayDeque<Request>()
    private var engine: TextToSpeech? = null
    private var ready = false
    private var current: Request? = null
    private var currentUsed: Utterance? = null
    private var watchdog: Runnable? = null
    private var shutdownTask: Runnable? = null

    private val listener = object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {}

        override fun onDone(utteranceId: String?) {
            main.post { if (current?.id == utteranceId) finishCurrent(true) }
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
            main.post { if (current?.id == utteranceId) finishCurrent(false) }
        }

        override fun onError(utteranceId: String?, errorCode: Int) {
            main.post { if (current?.id == utteranceId) finishCurrent(false) }
        }
    }

    fun speak(
        context: Context,
        candidates: List<Utterance>,
        rate: Float,
        volume: Float,
        id: String,
        onFinished: (Utterance?) -> Unit
    ) {
        val app = context.applicationContext
        main.post {
            queue.addLast(Request(id, candidates, rate, volume, onFinished))
            shutdownTask?.let { main.removeCallbacks(it) }
            shutdownTask = null
            ensureEngine(app)
        }
    }

    private fun ensureEngine(app: Context) {
        if (engine == null) {
            ready = false
            engine = TextToSpeech(app) { status -> main.post { onEngineInit(status) } }
            return
        }
        if (ready) pump()
    }

    private fun onEngineInit(status: Int) {
        val e = engine
        if (status != TextToSpeech.SUCCESS || e == null) {
            Log.w(TAG, "TextToSpeech engine failed to start")
            engine?.shutdown()
            engine = null
            ready = false
            while (true) {
                val r = queue.removeFirstOrNull() ?: break
                try { r.onFinished(null) } catch (_: Throwable) {}
            }
            return
        }
        e.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        e.setOnUtteranceProgressListener(listener)
        ready = true
        pump()
    }

    private fun pump() {
        if (current != null) return
        val e = engine ?: return
        val req = queue.removeFirstOrNull()
        if (req == null) {
            scheduleShutdown()
            return
        }
        current = req
        var chosen: Utterance? = null
        for (candidate in req.candidates) {
            val result = try { e.setLanguage(candidate.locale) } catch (_: Throwable) { TextToSpeech.LANG_NOT_SUPPORTED }
            if (result >= TextToSpeech.LANG_AVAILABLE) {
                chosen = candidate
                break
            }
        }
        if (chosen == null) {
            finishCurrent(false)
            return
        }
        currentUsed = chosen
        e.setSpeechRate(req.rate)
        val params = Bundle().apply { putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, req.volume) }
        val result = try { e.speak(chosen.text, TextToSpeech.QUEUE_FLUSH, params, req.id) } catch (_: Throwable) { TextToSpeech.ERROR }
        if (result != TextToSpeech.SUCCESS) {
            finishCurrent(false)
            return
        }
        val w = Runnable { finishCurrent(false) }
        watchdog = w
        main.postDelayed(w, 20_000L)
    }

    private fun finishCurrent(success: Boolean) {
        val req = current ?: return
        val used = if (success) currentUsed else null
        current = null
        currentUsed = null
        watchdog?.let { main.removeCallbacks(it) }
        watchdog = null
        try { req.onFinished(used) } catch (_: Throwable) {}
        pump()
    }

    private fun scheduleShutdown() {
        val task = Runnable {
            if (current == null && queue.isEmpty()) {
                engine?.shutdown()
                engine = null
                ready = false
            }
            shutdownTask = null
        }
        shutdownTask = task
        main.postDelayed(task, 3_000L)
    }

    /** Checks which languages the installed engine can really speak. */
    fun probe(context: Context, callback: (VoiceStatus) -> Unit) {
        val app = context.applicationContext
        main.post {
            var probeEngine: TextToSpeech? = null
            probeEngine = TextToSpeech(app) { status ->
                main.post {
                    val e = probeEngine
                    if (status != TextToSpeech.SUCCESS || e == null) {
                        callback(VoiceStatus(engineOk = false, bengali = false, english = false))
                    } else {
                        val bn = Voice.BENGALI.any { e.isLanguageAvailable(it) >= TextToSpeech.LANG_AVAILABLE }
                        val en = Voice.ENGLISH.any { e.isLanguageAvailable(it) >= TextToSpeech.LANG_AVAILABLE }
                        callback(VoiceStatus(engineOk = true, bengali = bn, english = en))
                    }
                    e?.shutdown()
                }
            }
        }
    }
}

/** Builds reminder speech and applies the user's voice settings. */
object Voice {

    val BENGALI: List<Locale> = listOf(
        Locale.forLanguageTag("bn-BD"),
        Locale.forLanguageTag("bn-IN"),
        Locale.forLanguageTag("bn")
    )
    val ENGLISH: List<Locale> = listOf(Locale.US, Locale.UK, Locale.ENGLISH)

    fun candidates(language: String, english: String, bengali: String?): List<VoiceSpeaker.Utterance> {
        val out = mutableListOf<VoiceSpeaker.Utterance>()
        if (language == "bn" && !bengali.isNullOrBlank()) {
            BENGALI.forEach { out += VoiceSpeaker.Utterance(bengali, it) }
        }
        // Always keep English as the safe fallback.
        ENGLISH.forEach { out += VoiceSpeaker.Utterance(english, it) }
        return out
    }

    /**
     * Speaks the reminder for [item] unless voice or reminders are off, or this exact reminder was
     * already spoken. [onFinished] is always called exactly once.
     */
    fun speakReminder(context: Context, item: RoutineItem, date: String, tag: String, onFinished: () -> Unit) {
        val store = SettingsStore.get(context)
        val s = store.current
        if (!s.voiceEnabled || !s.remindersEnabled) {
            onFinished()
            return
        }
        val key = "${item.id}|$date|${item.startMin}|$tag"
        if (!store.markSpoken(item.id, key)) {
            onFinished()
            return
        }
        VoiceSpeaker.speak(
            context,
            candidates(s.language, item.message, item.messageBn),
            s.speechRate,
            s.volume,
            key
        ) { onFinished() }
    }
}
