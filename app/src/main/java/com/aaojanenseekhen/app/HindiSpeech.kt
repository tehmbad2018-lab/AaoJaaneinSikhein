package com.aaojanenseekhen.app

import android.content.Context
import android.media.AudioAttributes
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class HindiSpeech(context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    @Volatile private var ready = false
    @Volatile private var pending: Triple<String, String, String?>? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    @Volatile private var sequenceId = 0
    private var delayedSecondPart: Runnable? = null

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.setAudioAttributes(AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build())
            tts?.setSpeechRate(0.82f)
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit

                override fun onDone(utteranceId: String?) {
                    val expectedId = sequenceId
                    if (utteranceId == "teacher-first-$expectedId") {
                        mainHandler.post {
                            if (sequenceId != expectedId || !ready) return@post
                            val secondPart = delayedSecondPart
                            if (secondPart != null) mainHandler.removeCallbacks(secondPart)
                            val next = Runnable {
                                if (sequenceId == expectedId && ready) {
                                    val text = secondPartText
                                    if (!text.isNullOrBlank()) {
                                        tts?.speak(text, TextToSpeech.QUEUE_ADD, null, "teacher-second-$expectedId")
                                    }
                                }
                            }
                            delayedSecondPart = next
                            mainHandler.postDelayed(next, 500L)
                        }
                    }
                }

                override fun onError(utteranceId: String?) = Unit
            })
            ready = true
            pending?.let { (first, language, second) ->
                pending = null
                if (second == null) speak(first, language) else speakWithPause(first, second, language)
            }
        }
    }

    @Volatile private var secondPartText: String? = null

    @Synchronized private fun prepareLanguage(language: String) {
        val locale = Locale.forLanguageTag(language)
        val result = tts?.setLanguage(locale) ?: TextToSpeech.ERROR
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts?.setLanguage(if (language.startsWith("en")) Locale.US else Locale("hi", "IN"))
        }
    }

    @Synchronized fun speak(text: String, language: String) {
        if (text.isBlank()) return
        if (!ready) { pending = Triple(text, language, null); return }
        sequenceId++
        delayedSecondPart?.let(mainHandler::removeCallbacks)
        delayedSecondPart = null
        secondPartText = null
        prepareLanguage(language)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "lesson-${sequenceId}-${System.nanoTime()}")
    }

    // Short pause between the spoken letter cue and its example.
    @Synchronized fun speakWithPause(firstPart: String, secondPart: String, language: String) {
        if (firstPart.isBlank() || secondPart.isBlank()) return
        if (!ready) { pending = Triple(firstPart, language, secondPart); return }
        sequenceId++
        val currentId = sequenceId
        delayedSecondPart?.let(mainHandler::removeCallbacks)
        delayedSecondPart = null
        secondPartText = secondPart
        prepareLanguage(language)
        tts?.speak(firstPart, TextToSpeech.QUEUE_FLUSH, null, "teacher-first-$currentId")
    }

    @Synchronized fun stop() {
        sequenceId++
        delayedSecondPart?.let(mainHandler::removeCallbacks)
        delayedSecondPart = null
        secondPartText = null
        tts?.stop()
    }

    @Synchronized fun shutdown() {
        ready = false
        pending = null
        stop()
        tts?.shutdown()
        tts = null
    }
}
