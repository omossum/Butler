package com.cherry.butler.core.data

import javax.inject.Inject
import javax.inject.Singleton

/** Removes what Butler keeps beside a chat when the chat or its messages are deleted. */
@Singleton
class ChatCleanup @Inject constructor(
    private val bookmarks: MessageBookmarks,
    private val secrets: SecretsStore,
    private val stats: StatsStore,
) {
    fun messages(chatId: Long, ids: List<Long>) {
        bookmarks.remove(chatId, ids.toSet())
        stats.remove(ids)
    }

    fun chat(chatId: Long, ids: List<Long>) {
        messages(chatId, ids)
        bookmarks.clearChat(chatId)
        secrets.clear(chatId)
    }
}
