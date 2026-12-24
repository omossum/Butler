package com.cherry.butler.core.platform

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import javax.swing.SwingUtilities
import kotlin.concurrent.thread

/** Windows' own voice, through System.Speech. The text goes in on stdin, never on the command line. */
@Singleton
class Speaker @Inject constructor(@ApplicationContext context: Context) : SpeakerCore() {
    private var process: Process? = null

    override fun say(text: String, done: () -> Unit) {
        val script = "[Console]::InputEncoding=[Text.Encoding]::UTF8; Add-Type -AssemblyName System.Speech; " +
            "\$s=New-Object System.Speech.Synthesis.SpeechSynthesizer; \$s.Rate=${((rate - 1f) * 8).toInt()}; \$v=@(\$s.GetInstalledVoices()); if ($voice -gt 0 -and \$v.Count) { \$s.SelectVoice(\$v[($voice - 1) % \$v.Count].VoiceInfo.Name) }; \$s.Speak([Console]::In.ReadToEnd())"
        val started = runCatching {
            ProcessBuilder("powershell", "-NoProfile", "-NonInteractive", "-Command", script).start()
        }.getOrNull() ?: return stop()
        process = started
        thread(isDaemon = true) {
            runCatching { started.outputStream.use { it.write(text.toByteArray()) } }
            val code = started.waitFor()
            SwingUtilities.invokeLater { if (process === started) { if (code == 0) done() else stop() } }
        }
    }

    override fun hush() {
        val old = process
        process = null
        old?.destroy()
    }
}
