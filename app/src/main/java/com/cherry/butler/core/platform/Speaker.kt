package com.cherry.butler.core.platform

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** The phone's own text-to-speech voice. */
@Singleton
class Speaker @Inject constructor(@ApplicationContext private val context: Context) : SpeakerCore() {
    private val main = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var ready = false
    private var waiting: (() -> Unit)? = null
    private var finished: (() -> Unit)? = null
    private var id = 0

    override fun say(text: String, done: () -> Unit) {
        finished = done
        val utterance = (++id).toString()
        val go = { tts?.setSpeechRate(rate)
            val voices = tts?.voices.orEmpty()
                .filter { it.locale.language == java.util.Locale.getDefault().language && !it.isNetworkConnectionRequired }
                .sortedBy { it.name }
            val picked = if (voice == 0) tts?.defaultVoice else voices.getOrNull((voice - 1) % voices.size.coerceAtLeast(1))
            picked?.let { tts?.voice = it }
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utterance); Unit }
        if (ready) return go()
        waiting = go
        if (tts != null) return
        tts = TextToSpeech(context) { status ->
            main.post {
                if (status != TextToSpeech.SUCCESS) {
                    tts = null
                    stop()
                    return@post
                }
                ready = true
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit
                    override fun onDone(utteranceId: String?) { main.post { if (utteranceId == id.toString()) finished?.invoke() } }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) { main.post { stop() } }
                })
                waiting?.invoke()
                waiting = null
            }
        }
    }

    override fun hush() {
        waiting = null
        tts?.stop()
    }
}
