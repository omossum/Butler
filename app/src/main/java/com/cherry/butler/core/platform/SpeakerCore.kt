package com.cherry.butler.core.platform

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Reads a reply aloud one sentence at a time, so it can pause, skip and stop. */
abstract class SpeakerCore {
    data class Now(val index: Int, val total: Int, val paused: Boolean)

    var now by mutableStateOf<Now?>(null)
        private set
    private var parts = emptyList<String>()
    private var run = 0
    var rate by mutableStateOf(1f)
        private set

    protected abstract fun say(text: String, done: () -> Unit)
    protected abstract fun hush()

    fun speak(text: String) {
        parts = text.replace(Regex("<[^>]*>|[*_`#>~]"), "")
            .split(Regex("(?<=[.!?…])\\s+|\\n+"))
            .map { it.trim() }.filter { it.isNotEmpty() }
            .flatMap { it.chunked(1000) }
        active = this
        play(0)
    }

    private fun play(index: Int) {
        val mine = ++run
        hush()
        if (index !in parts.indices) { now = null; return }
        now = Now(index, parts.size, false)
        say(parts[index]) { if (mine == run) play(index + 1) }
    }

    fun toggle() {
        val at = now ?: return
        if (at.paused) play(at.index) else { run++; hush(); now = at.copy(paused = true) }
    }

    fun skip(by: Int) { now?.let { play((it.index + by).coerceAtLeast(0)) } }

    val sentence: String get() = now?.let { parts.getOrNull(it.index) }.orEmpty()

    var voice by mutableStateOf(0)
        private set

    /** Steps through the device's voices; 0 is its default. */
    fun nextVoice() {
        voice = (voice + 1) % 6
        now?.let { if (!it.paused) play(it.index) }
    }

    fun faster() {
        rate = if (rate >= 1.5f) 0.75f else rate + 0.25f
        now?.let { if (!it.paused) play(it.index) }
    }

    fun stop() { run++; hush(); now = null }

    companion object {
        var active by mutableStateOf<SpeakerCore?>(null)
            private set
    }
}
