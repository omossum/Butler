package com.cherry.butler.feature.chat

import com.cherry.butler.core.data.MessageBookmarks.Bookmark
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cherry.butler.core.data.local.MessageEntity
import com.cherry.butler.ui.components.ButlerSheet

/** The message the log should scroll to next. */
object ChatFind {
    var target by mutableStateOf<Long?>(null)
}

/** Search this chat; with nothing typed it lists the bookmarked messages. */
@Composable
fun FindSheet(
    messages: List<MessageEntity>,
    bookmarks: List<Bookmark>,
    searchAll: suspend (String) -> List<MessageEntity>,
    onNote: (Bookmark, String) -> Unit,
    onPick: (chatId: Long?, messageId: Long) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var all by remember { mutableStateOf(false) }
    var elsewhere by remember { mutableStateOf(emptyList<MessageEntity>()) }
    var notes by remember { mutableStateOf(bookmarks.associate { it.messageId to it.note }) }
    LaunchedEffect(query, all) { elsewhere = if (all && query.isNotBlank()) searchAll(query.trim()) else emptyList() }
    val found = if (all) elsewhere else ChatSearch.matches(messages.map { it.text }, query).map { messages[it] }.asReversed()
    ButlerSheet(onDismiss = onDismiss, skipPartiallyExpanded = true) {
        Column(Modifier.navigationBarsPadding().imePadding().padding(20.dp)) {
            OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("Search") }, singleLine = true)
            TextButton(onClick = { all = !all }) { Text(if (all) "Searching all chats" else "Searching this chat") }
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (query.isBlank()) {
                    val here = messages.map { it.localId }.toSet()
                    bookmarks.filter { all || it.messageId in here }.asReversed().forEach { mark ->
                        Text(
                            mark.preview,
                            Modifier.fillMaxWidth().clickable { onPick(mark.chatId.takeIf { mark.messageId !in here }, mark.messageId); onDismiss() }.padding(vertical = 8.dp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        OutlinedTextField(notes[mark.messageId].orEmpty(), { notes = notes + (mark.messageId to it); onNote(mark, it) }, Modifier.fillMaxWidth(), label = { Text("Note") })
                    }
                } else {
                    val here = messages.map { it.localId }.toSet()
                    found.forEach { message ->
                        val at = (message.text.indexOf(query.trim(), ignoreCase = true) - 40).coerceAtLeast(0)
                        Text(
                            message.text.substring(at),
                            Modifier.fillMaxWidth().clickable { onPick(message.chatId.takeIf { message.localId !in here }, message.localId); onDismiss() }.padding(vertical = 10.dp),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
