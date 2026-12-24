package com.cherry.butler.feature.chat

import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cherry.butler.core.platform.SpeakerCore
import com.cherry.butler.ui.components.glassOrFill

/** Read-aloud controls, on the same Liquid Glass as the rest of the frame. */
@Composable
fun MediaBar(modifier: Modifier = Modifier) {
    val speaker = SpeakerCore.active ?: return
    val now = speaker.now ?: return
    val tint = MaterialTheme.colorScheme.onSurface
    androidx.compose.foundation.layout.Column(modifier) {
        if (com.cherry.butler.core.data.UiPrefs.sentence) Text(
            speaker.sentence,
            Modifier.widthIn(max = 300.dp).glassOrFill(RoundedCornerShape(12.dp), fill = MaterialTheme.colorScheme.surfaceContainerHigh).padding(10.dp),
            style = MaterialTheme.typography.bodySmall,
            color = tint,
            maxLines = 2,
        )
    Row(
        modifier = Modifier
            .glassOrFill(RoundedCornerShape(24.dp), fill = MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = { speaker.skip(-1) }) { Icon(Icons.Rounded.SkipPrevious, "Previous sentence", tint = tint) }
        IconButton(onClick = { speaker.toggle() }) {
            Icon(if (now.paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause, if (now.paused) "Play" else "Pause", tint = tint)
        }
        IconButton(onClick = { speaker.skip(1) }) { Icon(Icons.Rounded.SkipNext, "Next sentence", tint = tint) }
        TextButton(onClick = { speaker.nextVoice() }) { Text(if (speaker.voice == 0) "Voice" else "Voice ${speaker.voice}", color = tint) }
        TextButton(onClick = { speaker.faster() }) { Text("${speaker.rate}x", color = tint) }
        IconButton(onClick = { speaker.stop() }) { Icon(Icons.Rounded.Close, "Stop reading", tint = tint) }
    }
    }
}
