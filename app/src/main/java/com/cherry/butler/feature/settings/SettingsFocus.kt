package com.cherry.butler.feature.settings

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import kotlinx.coroutines.delay

/** The setting a search asked for. */
object SettingsFocus {
    var word by mutableStateOf<String?>(null)
}

/** Scrolls to the searched row and tints it for a moment. */
@OptIn(ExperimentalFoundationApi::class)
fun Modifier.settingsFocus(title: String): Modifier = composed {
    val word = SettingsFocus.word
    if (word == null || !title.contains(word, ignoreCase = true)) return@composed this
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(word) {
        delay(300)
        requester.bringIntoView()
        delay(2000)
        SettingsFocus.word = null
    }
    bringIntoViewRequester(requester).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
}
