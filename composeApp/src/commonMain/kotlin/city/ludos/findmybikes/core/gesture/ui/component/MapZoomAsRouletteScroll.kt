/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 08, 2025 by nackko.
 */

package city.ludos.findmybikes.core.gesture.ui.component

import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.launch
import kotlin.math.log2

@Composable
internal fun MapZoomAsRouletteScroll(
    listState: LazyListState,
    detentSize: Dp,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val enabledState = rememberUpdatedState(newValue = enabled)
    val detentSizePx = with(LocalDensity.current) { detentSize.toPx() }

    Box(
        modifier = modifier,
    ) {
        content()

        // Sibling overlay declared after content: it wins the hit-test over the
        // covered native map view, so the detectors receive unconsumed events.
        // Placing them on an ancestor instead starves them, because the native
        // view consumes the events first (spike S0).
        Box(
            modifier =
                Modifier
                    .testTag(tag = MAP_ZOOM_OVERLAY_TAG)
                    .matchParentSize()
                    .pointerInput(listState, detentSizePx) {
                        detectTransformGestures(panZoomLock = true) { _, _, zoom, _ ->
                            if (!enabledState.value) return@detectTransformGestures

                            val scrollDelta =
                                ZoomGestureMath.scrollDeltaFromRatio(
                                    zoomRatio = zoom,
                                    detentSizePx = detentSizePx,
                                )
                            if (scrollDelta == 0f) return@detectTransformGestures

                            coroutineScope.launch {
                                listState.scroll(scrollPriority = MutatePriority.UserInput) {
                                    scrollBy(scrollDelta)
                                }
                            }
                        }
                    }.pointerInput(listState, detentSizePx) {
                        detectTapGestures(
                            onDoubleTap = { _ ->
                                if (!enabledState.value) return@detectTapGestures

                                coroutineScope.launch {
                                    listState.animateScrollBy(value = -detentSizePx)
                                }
                            },
                        )
                    },
        )
    }
}

internal object ZoomGestureMath {
    /**
     * Ratio-based mapping: doubling the finger spread scrolls exactly one detent
     * toward the first station, halving it scrolls one detent the other way.
     * Invariant to the initial pointer spread, and per-event deltas sum to the
     * delta of the cumulative ratio (log of a product is the sum of logs).
     */
    fun scrollDeltaFromRatio(
        zoomRatio: Float,
        detentSizePx: Float,
    ): Float {
        if (zoomRatio <= 0f || !zoomRatio.isFinite()) return 0f

        val scrollDelta = -log2(zoomRatio) * detentSizePx

        // Normalize -0.0f (identity ratio) so equality checks behave.
        return if (scrollDelta == 0f) 0f else scrollDelta
    }
}

internal const val MAP_ZOOM_OVERLAY_TAG = "MapZoomAsRouletteScroll:Overlay"
