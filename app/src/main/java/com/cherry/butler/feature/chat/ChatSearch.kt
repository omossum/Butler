package com.cherry.butler.feature.chat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.cherry.butler.ui.components.glassOrFill

/** Search inside one chat. Works on the message texts in list order and returns list positions. */
object ChatSearch {
    fun matches(texts: List<String>, query: String): List<Int> {
        val needle = query.trim()
        if (needle.isEmpty()) return emptyList()
        return texts.indices.filter { texts[it].contains(needle, ignoreCase = true) }
    }

    /** The next or previous match after [current], wrapping around. Null when there are no matches. */
    fun step(matches: List<Int>, current: Int?, forward: Boolean): Int? {
        if (matches.isEmpty()) return null
        val at = matches.indexOf(current)
        return when {
            at < 0 -> if (forward) matches.first() else matches.last()
            forward -> matches[(at + 1) % matches.size]
            else -> matches[(at - 1 + matches.size) % matches.size]
        }
    }
}

/** Shown while the chat is scrolled away from the newest message. */
@Composable
fun JumpToBottomButton(visible: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AnimatedVisibility(visible = visible, modifier = modifier, enter = fadeIn(), exit = fadeOut()) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .glassOrFill(CircleShape, fill = MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable(onClickLabel = "Jump to the latest message", onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
        }
    }
}
