package com.cherry.butler.core.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** The unsent text of each chat's composer, so leaving a chat never loses what was typed. */
@Singleton
class ChatDrafts @Inject constructor(@ApplicationContext context: Context) {
    private val prefs = context.getSharedPreferences("butler_drafts", Context.MODE_PRIVATE)

    fun get(chatId: Long): String = prefs.getString(key(chatId), "").orEmpty()

    fun set(chatId: Long, text: String) {
        val editor = prefs.edit()
        if (text.isBlank()) editor.remove(key(chatId)) else editor.putString(key(chatId), text.take(MAX_CHARS))
        editor.apply()
    }

    fun clear(chatId: Long) = set(chatId, "")

    private fun key(chatId: Long) = "draft_$chatId"

    companion object {
        const val MAX_CHARS = 20_000
    }
}
