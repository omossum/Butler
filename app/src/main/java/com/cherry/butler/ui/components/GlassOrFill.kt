package com.cherry.butler.ui.components

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import com.cherry.butler.core.design.Lift

/**
 * One call for a surface that is Liquid Glass under Depth Lifted and the user's own colour
 * everywhere else (other looks, battery saver, devices that cannot run the shader).
 *
 * [fill] is the plain colour used when glass is off. [tint] washes the glass with a colour so a
 * custom colour still shows through it; leave it unspecified for clear glass.
 * Use it for cards, chips, buttons and keys. Text you read stays off glass, as in Glass.kt.
 */
@Composable
fun Modifier.glassOrFill(
    shape: Shape,
    fill: Color,
    tint: Color = Color.Unspecified,
    lift: Lift? = Lift.Rest,
): Modifier =
    if (glassAvailable()) this.glassPane(shape, lift = lift, tint = tint)
    else this.background(fill, shape).clip(shape)
