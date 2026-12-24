package com.cherry.butler.feature.settings

import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import com.cherry.butler.core.generation.ReplyStats
import com.cherry.butler.core.data.StatsStore
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.cherry.butler.core.data.DicePrefs
import com.cherry.butler.core.data.SettingsBackup
import com.cherry.butler.core.data.UiPrefs

/** Saves settings, bookmarks and secrets to a file, and reads them back. */
@Composable
internal fun BackupSection(viewModel: SettingsViewModel) = SettingsSection(title = "Backup") { BackupRows(viewModel) }

@Composable
private fun BackupRows(viewModel: SettingsViewModel) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val backup = remember(context) { SettingsBackup(context.applicationContext) }
    var note by remember { mutableStateOf<String?>(null) }
    var password by remember { mutableStateOf("") }
    var secrets by remember { mutableStateOf(true) }
    val stats = remember(context) { StatsStore(context.applicationContext) }
    OutlinedTextField(password, { password = it }, label = { Text("Backup password (optional)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
    LinkRow(title = "Secrets in backup", subtitle = if (secrets) "Included" else "Left out", onClick = { secrets = !secrets })
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            note = runCatching {
                val text = backup.export(password, secrets, viewModel.exportLorebooks())
                context.contentResolver.openOutputStream(uri)!!.use { it.write(text.toByteArray()) }
                "Saved. Keep this file private."
            }.getOrElse { "Couldn't save the backup." }
        }
    }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            note = runCatching {
                val text = context.contentResolver.openInputStream(uri)!!.use { it.readBytes().decodeToString() }
                val count = backup.import(text, password)
                viewModel.importLorebooks(backup.lorebooks(text, password))
                "Restored $count settings. Restart Butler to apply them."
            }.getOrElse { "Couldn't read that backup. Check the password." }
        }
    }
    LinkRow(title = "Export backup", subtitle = note, onClick = { save.launch("butler-backup.json") })
    LinkRow(title = "Import backup", subtitle = null, onClick = { open.launch(arrayOf("*/*")) })
}

@Composable
internal fun ExtrasSection() {
    val context = LocalContext.current
    val stats = remember(context) { StatsStore(context.applicationContext) }
    SettingsSection(title = "Extras") {
        val dice = remember(context) { DicePrefs(context.applicationContext) }
        LinkRow(title = "Dice rolls (/roll)", subtitle = if (DicePrefs.on) "On" else "Off", onClick = { dice.set(!DicePrefs.on) })
        LinkRow(title = "Reply stats", subtitle = if (ReplyStats.on) "On" else "Off", onClick = { stats.setOn(!ReplyStats.on) })
    }
}

@Composable
internal fun ChatScreenSection() {
    val context = LocalContext.current
    remember(context) { UiPrefs.load(context) }
    fun flag(on: Boolean) = if (on) "On" else "Off"
    SettingsSection(title = "Chat screen") {
        val next = when (UiPrefs.width) { 66 -> 78; 78 -> 92; else -> 66 }
        LinkRow(title = "Your message width", subtitle = "${UiPrefs.width}% of the screen", onClick = { UiPrefs.save(context, width = next) })
        LinkRow(title = "Jump to bottom button", subtitle = flag(UiPrefs.jump), onClick = { UiPrefs.save(context, jump = !UiPrefs.jump) })
        LinkRow(title = "Previously on", subtitle = flag(UiPrefs.recap), onClick = { UiPrefs.save(context, recap = !UiPrefs.recap) })
        LinkRow(title = "Sentence while reading aloud", subtitle = flag(UiPrefs.sentence), onClick = { UiPrefs.save(context, sentence = !UiPrefs.sentence) })
    }
}
