package com.cherry.butler.core.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/** Starred messages, kept on the device. A message is identified by its chat and its local row id. */
@Singleton
class MessageBookmarks @Inject constructor(@ApplicationContext context: Context) {
    data class Bookmark(val chatId: Long, val messageId: Long, val preview: String, val savedAt: Long, val note: String = "")

    private val prefs = context.getSharedPreferences("butler_bookmarks", Context.MODE_PRIVATE)
    private val _all = MutableStateFlow(load())
    val all: StateFlow<List<Bookmark>> = _all.asStateFlow()

    fun isBookmarked(chatId: Long, messageId: Long) =
        _all.value.any { it.chatId == chatId && it.messageId == messageId }

    fun forChat(chatId: Long): List<Bookmark> = _all.value.filter { it.chatId == chatId }

    fun toggle(chatId: Long, messageId: Long, text: String) {
        val current = _all.value
        val next = if (isBookmarked(chatId, messageId)) {
            current.filterNot { it.chatId == chatId && it.messageId == messageId }
        } else {
            current + Bookmark(chatId, messageId, text.trim().take(PREVIEW_CHARS), System.currentTimeMillis())
        }
        _all.value = next
        save(next)
    }

    fun setNote(chatId: Long, messageId: Long, note: String) {
        val next = _all.value.map { if (it.chatId == chatId && it.messageId == messageId) it.copy(note = note) else it }
        _all.value = next
        save(next)
    }

    fun remove(chatId: Long, ids: Set<Long>) {
        val next = _all.value.filterNot { it.chatId == chatId && it.messageId in ids }
        _all.value = next
        save(next)
    }

    fun clearChat(chatId: Long) {
        val next = _all.value.filterNot { it.chatId == chatId }
        _all.value = next
        save(next)
    }

    private fun load(): List<Bookmark> = try {
        val array = JSONArray(prefs.getString(KEY, "[]"))
        List(array.length()) { index ->
            val item = array.getJSONObject(index)
            Bookmark(item.getLong("c"), item.getLong("m"), item.optString("p"), item.optLong("t"), item.optString("n"))
        }
    } catch (e: Exception) {
        emptyList()
    }

    private fun save(list: List<Bookmark>) {
        val array = JSONArray()
        for (item in list) {
            array.put(JSONObject().put("c", item.chatId).put("m", item.messageId).put("p", item.preview).put("t", item.savedAt).put("n", item.note))
        }
        prefs.edit().putString(KEY, array.toString()).apply()
    }

    private companion object {
        const val KEY = "bookmarks"
        const val PREVIEW_CHARS = 160
    }
}
