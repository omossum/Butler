package com.cherry.butler.feature.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val INDEX = listOf(
    SettingsPage.Look to "theme,colour,color,accent,depth,liquid glass,font,text size,chat layout,bubble skin,background,home list,message width,jump to bottom,previously on,recap,sentence",
    SettingsPage.Chat to "keyboard,send,write for me,memory,compact,pictures,thinking words,dice,roll,reply stats",
    SettingsPage.Thinking to "thinking line,heart dither,thought",
    SettingsPage.Profiles to "look profiles,saved looks,share",
    SettingsPage.Specials to "butter mode,highlights,rich typing",
    SettingsPage.Model to "model,proxy,api key,prompts,generation,temperature,agent mode,openrouter",
    SettingsPage.App to "notifications,blocked,lock,battery,background,updates,backup,export,import,password,diagnostics",
)

/** Finds a setting by name and opens the page it is on. */
@Composable
internal fun SettingsSearch(onOpenPage: (SettingsPage) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().padding(horizontal = 16.dp), label = { Text("Search settings") }, singleLine = true)
    val needle = query.trim()
    if (needle.isEmpty()) return
    val found = INDEX.flatMap { (page, words) -> words.split(',').filter { it.contains(needle, ignoreCase = true) }.map { it to page } }
    if (found.isEmpty()) Text("No setting matches.", Modifier.padding(16.dp))
    found.forEach { (word, page) ->
        LinkRow(title = word.replaceFirstChar { it.uppercase() }, subtitle = page.title, onClick = { onOpenPage(page) })
    }
}
