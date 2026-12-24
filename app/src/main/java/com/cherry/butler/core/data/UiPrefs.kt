package com.cherry.butler.core.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Small choices about the chat screen. */
object UiPrefs {
    var width by mutableStateOf(78)
        private set
    var jump by mutableStateOf(true)
        private set
    var recap by mutableStateOf(true)
        private set
    var sentence by mutableStateOf(true)
        private set

    fun load(context: Context) {
        val p = context.getSharedPreferences("butler_ui", Context.MODE_PRIVATE)
        width = p.getInt("width", 78)
        jump = p.getBoolean("jump", true)
        recap = p.getBoolean("recap", true)
        sentence = p.getBoolean("sentence", true)
    }

    fun save(context: Context, width: Int = this.width, jump: Boolean = this.jump, recap: Boolean = this.recap, sentence: Boolean = this.sentence) {
        context.getSharedPreferences("butler_ui", Context.MODE_PRIVATE).edit()
            .putInt("width", width).putBoolean("jump", jump).putBoolean("recap", recap).putBoolean("sentence", sentence).apply()
        load(context)
    }
}
