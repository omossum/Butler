package com.cherry.butler.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.cherry.butler.ui.components.glassOrFill

/**
 * Extra looks for the chat bubbles, on top of the Bubbles layout. Classic is the bubble Butler
 * already draws and is the default, so nothing changes until another skin is picked.
 */
enum class BubbleSkin(val key: String, val label: String, val blurb: String) {
    Classic("classic", "Classic", "Butler's own bubbles, as they are"),
    Rounded("rounded", "Rounded", "Big soft corners all round"),
    Tailed("tailed", "Tailed", "A small tail points at the speaker"),
    Outlined("outlined", "Outlined", "A thin outline and no fill"),
    Soft("soft", "Soft", "Very round, lightly filled"),
    Notched("notched", "Notched", "Cut corners, to match the pixel butler"),
    Glass("glass", "Glass", "Liquid Glass tinted with the bubble colour"),
}

val LocalBubbleSkin = staticCompositionLocalOf { BubbleSkin.Classic }

/** The bubble's outline. [mine] is the player's own line, which sits on the end side. */
fun BubbleSkin.shape(mine: Boolean): Shape = when (this) {
    BubbleSkin.Classic -> RoundedCornerShape(16.dp)
    BubbleSkin.Rounded -> RoundedCornerShape(20.dp)
    BubbleSkin.Tailed ->
        if (mine) RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp) else RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp)
    BubbleSkin.Outlined -> RoundedCornerShape(12.dp)
    BubbleSkin.Soft -> RoundedCornerShape(28.dp)
    BubbleSkin.Notched -> CutCornerShape(8.dp)
    BubbleSkin.Glass -> RoundedCornerShape(16.dp)
}

/**
 * Draws the skin's background and edge. For Classic it returns the modifier unchanged, so keep
 * using the existing bubble code for that skin. [fill] and [edge] are the colours the bubble
 * already uses, so custom colours carry over. Glass is real Liquid Glass under Depth Lifted,
 * washed with [fill], and a translucent fill with an edge everywhere else.
 */
@Composable
fun Modifier.bubbleSkin(skin: BubbleSkin, mine: Boolean, fill: Color, edge: Color): Modifier {
    if (skin == BubbleSkin.Classic) return this
    val shape = skin.shape(mine)
    val styled = when (skin) {
        BubbleSkin.Outlined -> this.border(1.dp, edge, shape)
        BubbleSkin.Glass -> this
            .glassOrFill(shape, fill = fill.copy(alpha = fill.alpha * 0.35f), tint = fill.copy(alpha = fill.alpha * 0.25f), lift = null)
            .border(1.dp, edge, shape)
        BubbleSkin.Soft -> this.background(fill.copy(alpha = fill.alpha * 0.7f), shape)
        else -> this.background(fill, shape)
    }
    return styled.clip(shape)
}
