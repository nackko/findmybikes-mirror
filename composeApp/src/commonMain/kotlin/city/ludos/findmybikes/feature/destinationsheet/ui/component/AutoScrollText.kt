/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 21, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Single-line text that auto-scrolls horizontally *back and forth* when it overflows.
 *
 * No clipping, no fades, no duplication:
 * - We measure the text at its natural width (unconstrained).
 * - We layout the container at its normal width.
 * - We place the full-width text with a negative/positive X offset so the entire string
 *   becomes readable as it moves.
 */
@Composable
internal fun OverflowScrollText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    speedDpPerSecond: Float = ANIMATION_SPEED_DP_PER_SECOND,
    edgePauseMillis: Int = ANIMATION_EDGES_PAUSE_MILLIS,
    minDurationMillis: Int = ANIMATION_MINIMUM_DURATION_MILLIS,
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    // Measure the text WITHOUT constraints so we get its true width.
    val textLayout =
        textMeasurer.measure(
            text = text,
            style = style,
            maxLines = 1,
            overflow = TextOverflow.Clip, // we want the full intrinsic width
            softWrap = false,
        )
    val textWidthPx = textLayout.size.width
    val textHeightPx = textLayout.size.height

    BoxWithConstraints(
        modifier =
            modifier
                .clipToBounds(),
    ) {
        val containerWidthPx = with(density) { maxWidth.roundToPx() }
        val overflow = textWidthPx > containerWidthPx

        if (!overflow) {
            Text(
                text = text,
                style = style,
                color = color,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth(),
            )
            return@BoxWithConstraints
        }

        // Distance to travel so both ends of the string become fully visible
        val travelPx = (textWidthPx - containerWidthPx).toFloat()
        val offset = remember(text, containerWidthPx) { Animatable(0f) }

        val speedPxPerSec = with(density) { speedDpPerSecond.dp.toPx() }.coerceAtLeast(1f)
        val computedDuration = max((travelPx / speedPxPerSec * 1000f).roundToInt(), minDurationMillis)

        LaunchedEffect(text, travelPx, computedDuration, edgePauseMillis) {
            offset.snapTo(0f)
            while (true) {
                offset.animateTo(
                    targetValue = travelPx,
                    animationSpec = tween(durationMillis = computedDuration, easing = LinearEasing),
                )
                if (edgePauseMillis > 0) delay(edgePauseMillis.toLong())
                offset.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = computedDuration, easing = LinearEasing),
                )
                if (edgePauseMillis > 0) delay(edgePauseMillis.toLong())
            }
        }

        // Custom Layout so we can measure the Text unconstrained and place it beyond bounds.
        Layout(
            content = {
                Text(
                    text = text,
                    style = style,
                    color = color,
                    maxLines = 1,
                    softWrap = false,
                )
            },
            modifier = Modifier.fillMaxWidth(),
        ) { measurables, constraints ->
            // Measure child with NO width constraint so it can be wider than the parent.
            val placeable = measurables.first().measure(Constraints())

            val width = constraints.maxWidth // container width
            val height = placeable.height.coerceAtLeast(textHeightPx)

            layout(width, height) {
                // Place the full-width text with a negative offset so it can extend outside.
                placeable.placeRelative(x = (-offset.value).roundToInt(), y = 0)
            }
        }
    }
}

private const val ANIMATION_SPEED_DP_PER_SECOND = 60.0f
private const val ANIMATION_EDGES_PAUSE_MILLIS = 500
private const val ANIMATION_MINIMUM_DURATION_MILLIS = 1200
