package com.cherry.butler.core.generation

import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import java.util.Locale

/** Rough numbers about a reply, for a small line under it. Tokens are estimated at four characters each. */
object ReplyStats {
    var on: Boolean by androidx.compose.runtime.mutableStateOf(true)

    /** Each reply's line, by local row id, for as long as the app runs. */
    val lines = androidx.compose.runtime.mutableStateMapOf<Long, String>()

    fun estimateTokens(text: String): Int = if (text.isBlank()) 0 else (text.length + 3) / 4

    fun tokensPerSecond(tokens: Int, millis: Long): Double? =
        if (tokens <= 0 || millis <= 0L) null else tokens * 1000.0 / millis

    /** For example "~420 tokens, 38.5 tok/s, first token 0.8 s". */
    fun summary(text: String, firstTokenMillis: Long?, totalMillis: Long): String {
        val tokens = estimateTokens(text)
        val parts = mutableListOf("~$tokens tokens")
        tokensPerSecond(tokens, totalMillis)?.let { parts += String.format(Locale.US, "%.1f tok/s", it) }
        firstTokenMillis?.takeIf { it >= 0 }?.let { parts += String.format(Locale.US, "first token %.1f s", it / 1000.0) }
        return parts.joinToString(", ")
    }
}
