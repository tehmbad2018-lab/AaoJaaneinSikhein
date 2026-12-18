package com.aaojanenseekhen.app

import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import java.util.Locale

class HindiSpeech(context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    @Volatile private var ready = false
    @Volatile private var pending: Pair<String, String>? = null

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.setAudioAttributes(AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build())
            tts?.setSpeechRate(0.82f)
            ready = true
            pending?.let { (text, lang) -> pending = null; speak(text, lang) }
        }
    }

    @Synchronized fun speak(text: String, language: String) {
        if (text.isBlank()) return
        if (!ready) { pending = text to language; return }
        val locale = Locale.forLanguageTag(language)
        val result = tts?.setLanguage(locale) ?: TextToSpeech.ERROR
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts?.setLanguage(if (language.startsWith("en")) Locale.US else Locale("hi", "IN"))
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "lesson-${System.nanoTime()}")
    }

    @Synchronized fun stop() { tts?.stop() }

    @Synchronized fun shutdown() {
        ready = false
        pending = null
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
