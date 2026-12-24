package com.cherry.butler.feature.chat

import com.cherry.butler.core.data.SecretsStore.Notes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cherry.butler.core.data.SecretsStore.Secret
import com.cherry.butler.ui.components.ButlerSheet

@Composable
fun SecretsSheet(initial: List<Secret>, initialNotes: Notes, onSave: (List<Secret>) -> Unit, onNotes: (Notes) -> Unit, onDismiss: () -> Unit) {
    var notes by remember { mutableStateOf(initialNotes) }
    fun keep(n: Notes) { notes = n; onNotes(n) }
    var list by remember { mutableStateOf(initial) }
    var who by remember { mutableStateOf("") }
    var what by remember { mutableStateOf("") }
    ButlerSheet(onDismiss = onDismiss, skipPartiallyExpanded = true) {
        Column(
            Modifier.navigationBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Scene and notes", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(notes.present, { keep(notes.copy(present = it)) }, Modifier.fillMaxWidth(), label = { Text("Who is here (comma separated)") })
            OutlinedTextField(notes.place, { keep(notes.copy(place = it)) }, Modifier.fillMaxWidth(), label = { Text("Place") })
            OutlinedTextField(notes.time, { keep(notes.copy(time = it)) }, Modifier.fillMaxWidth(), label = { Text("Time") })
            OutlinedTextField(notes.characters, { keep(notes.copy(characters = it)) }, Modifier.fillMaxWidth(), label = { Text("Relationships, promises, injuries") })
            Text("Secrets", style = MaterialTheme.typography.titleLarge)
            Text("Told to one character. The model is asked to keep it from everyone else.", style = MaterialTheme.typography.bodySmall)
            list.forEachIndexed { index, secret ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${secret.who}: ${secret.what}", Modifier.weight(1f))
                    TextButton(onClick = { list = list.mapIndexed { i, s -> if (i == index) s.copy(revealed = !s.revealed) else s }; onSave(list) }) {
                        Text(if (secret.revealed) "Hide" else "Reveal")
                    }
                    TextButton(onClick = { list = list.filterIndexed { i, _ -> i != index }; onSave(list) }) { Text("Remove") }
                }
            }
            OutlinedTextField(who, { who = it }, Modifier.fillMaxWidth(), label = { Text("Who knows it (one or more names)") }, singleLine = true)
            Row(Modifier.horizontalScroll(rememberScrollState())) {
                notes.present.split(',').map { it.trim() }.filter { it.isNotEmpty() }.forEach { name ->
                    TextButton(onClick = { who = if (who.isBlank()) name else "$who, $name" }) { Text("+ $name") }
                }
            }
            OutlinedTextField(what, { what = it }, Modifier.fillMaxWidth(), label = { Text("The secret") })
            TextButton(
                enabled = who.isNotBlank() && what.isNotBlank(),
                onClick = { list = list + Secret(who.trim(), what.trim()); what = ""; onSave(list) },
            ) { Text("Add secret") }
        }
    }
}
