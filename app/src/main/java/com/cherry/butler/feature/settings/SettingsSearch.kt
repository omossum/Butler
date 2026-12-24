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
    SettingsPage.Look to "Theme,Chat layout,Bubble skin,Home list,Chat text,Background,Thinking line,Chat font,App font,Your message width,Jump to bottom,Previously on,Sentence while reading",
    SettingsPage.Chat to "Keyboard closes,Send with,Compact,Dice rolls,Reply stats",
    SettingsPage.App to "Export backup,Import backup,Secrets in backup",
    SettingsPage.Model to "Temperature,Top P,Top K,Repetition penalty",
    SettingsPage.Specials to "Butter mode,Highlights,Rich typing",
    SettingsPage.Chat to "write for me,memory,pictures,thinking words",
    SettingsPage.Look to "color,accent,depth,liquid glass",
    SettingsPage.Model to "model,proxy,api key,prompts,agent mode,openrouter",
    SettingsPage.App to "notifications,blocked,lock,battery,updates,diagnostics",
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
        LinkRow(title = word.replaceFirstChar { it.uppercase() }, subtitle = page.title, onClick = { SettingsFocus.word = word; onOpenPage(page) })
    }
}
