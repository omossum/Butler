package com.cherry.butler.feature.chat

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.cherry.butler.ui.components.glassOrFill
import kotlinx.coroutines.delay

/** The roll waiting to be shown. A new object each time, so equal totals still animate. */
object DiceRoll {
    class Result(val total: Int, val low: Int, val high: Int)
    var pending by mutableStateOf<Result?>(null)
}

/** A die in the theme's accent colour that tumbles, then lands on the total. */
@Composable
fun DiceRollOverlay(modifier: Modifier = Modifier) {
    val roll = DiceRoll.pending ?: return
    val spin = remember(roll) { Animatable(0f) }
    var face by remember(roll) { mutableStateOf(roll.low) }
    LaunchedEffect(roll) {
        spin.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) { face = (roll.low..roll.high).random() }
        face = roll.total
        delay(1200)
        DiceRoll.pending = null
    }
    Box(
        modifier
            .size(96.dp)
            .graphicsLayer {
                rotationZ = spin.value * 720f
                val grow = 0.6f + 0.4f * spin.value
                scaleX = grow
                scaleY = grow
            }
            .glassOrFill(RoundedCornerShape(20.dp), fill = MaterialTheme.colorScheme.primary, tint = MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        Text("$face", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onPrimary)
    }
}
