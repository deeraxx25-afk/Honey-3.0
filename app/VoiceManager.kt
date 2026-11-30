
package com.honey.assistant

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class VoiceManager(
    context: Context
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech =
        TextToSpeech(context.applicationContext, this)

    private var ready = false

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.US)

            ready = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED

            tts.setSpeechRate(0.92f)
            tts.setPitch(1.08f)
        }
    }

    fun speak(message: String) {
        if (ready && message.isNotBlank()) {
            tts.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "HONEY_SPEECH"
            )
        }
    }

    fun stop() {
        tts.stop()
    }

    fun release() {
        tts.stop()
        tts.shutdown()
    }
}
