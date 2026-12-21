package com.cherry.butler.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.cherry.butler.core.design.ButlerTheme
import com.cherry.butler.ui.components.hairline
import com.cherry.butler.ui.components.hairlineFrame
import kotlin.math.sin

/** One heart, seven grid pixels wide and six tall. */
private val HEART = listOf(
    ".##.##.",
    "#######",
    "#######",
    ".#####.",
    "..###..",
    "...#...",
)
private const val HEART_COLS = 7
private const val HEART_ROWS = 6
private const val HEART_TWO_PI = (2.0 * Math.PI).toFloat()

/**
 * Soft grey hearts in place of dots. Two waves drift along the row, as in the dither bands, and
 * the hearts thicken as the thought grows. With [still] the hearts hold one frame, for a finished thought.
 */
@Composable
fun HeartDither(length: Int, modifier: Modifier = Modifier, still: Boolean = false) {
    val grey = ButlerTheme.colors.textLow
    val shown = rememberOnScreen()
    val clock = rememberThinkingClock(running = shown.value && !still)
    val fill = 0.25f + 0.65f * (length / 1_500f).coerceIn(0f, 1f)
    Box(
        modifier.onScreen(shown).drawBehind {
            val phase = if (still) 0.25f else (clock.value / 1_000_000L % 3_600L) / 3_600f
            val px = 2.dp.toPx().coerceAtLeast(1f)
            val cellW = HEART_COLS * px * 1.7f
            val cellH = HEART_ROWS * px * 1.7f
            val cols = (size.width / cellW).toInt().coerceAtLeast(1)
            val rows = (size.height / cellH).toInt().coerceAtLeast(1)
            val offsetY = (size.height - rows * cellH) / 2f
            for (j in 0 until rows) for (i in 0 until cols) {
                val x = (i + 0.5f) / cols
                val y = (j + 0.5f) / rows
                val wave = 0.55f + 0.3f * sin((x * 1.4f + y * 0.9f - phase) * HEART_TWO_PI) + 0.15f * sin((x * 2.6f - y * 1.7f + phase * 2f) * HEART_TWO_PI)
                val ramp = 0.4f + 0.6f * (x / 0.15f).coerceIn(0f, 1f)
                val level = fill * wave * ramp
                if (level < 0.16f) continue
                val color = grey.copy(alpha = (grey.alpha * (0.15f + level)).coerceIn(0.1f, 1f))
                val left = i * cellW + (cellW - HEART_COLS * px) / 2f
                val top = offsetY + j * cellH + (cellH - HEART_ROWS * px) / 2f
                for (r in 0 until HEART_ROWS) for (c in 0 until HEART_COLS) {
                    if (HEART[r][c] == '#') drawRect(color, topLeft = Offset(left + c * px, top + r * px), size = Size(px, px))
                }
            }
        },
    )
}

/** A finished thought as two squares joined in one frame: still grey hearts, then the arrow. */
@Composable
fun HeartThoughtBox(onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val outline = ButlerTheme.colors.outlineFaint
    val square = 40.dp
    Row(
        modifier = modifier
            .height(square)
            .hairlineFrame(outline)
            .clickable(onClickLabel = "Read the thought", onClick = onOpen),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(square)) {
            HeartDither(length = 600, modifier = Modifier.matchParentSize(), still = true)
        }
        Box(Modifier.width(hairline()).fillMaxHeight().background(outline))
        Box(Modifier.size(square), contentAlignment = Alignment.Center) {
            Icon(imageVector = Icons.Rounded.ExpandLess, contentDescription = null, tint = ButlerTheme.colors.textLow, modifier = Modifier.size(18.dp))
        }
    }
}
