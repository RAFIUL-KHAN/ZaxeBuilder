package com.zaxe.builder.feature.narrator

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class MultilingualVoiceController(context: Context) {
    private var tts: TextToSpeech? = null
    private var isInitialized = false

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("bn", "IN") // Default Bengali / English hybrid
                isInitialized = true
            }
        }
    }

    fun speak(text: String, languageCode: String = "bn-IN") {
        if (!isInitialized) return
        val loc = when (languageCode) {
            "hi-IN" -> Locale("hi", "IN")
            "en-US" -> Locale.US
            "te-IN" -> Locale("te", "IN")
            else -> Locale("bn", "IN")
        }
        tts?.language = loc
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}
