/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 12, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class DestinationSheetFavoriteListItemDragHandleTest {
    private class RecordingHaptic : HapticFeedback {
        val calls = mutableListOf<HapticFeedbackType>()

        override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
            calls += hapticFeedbackType
        }
    }

    /**
     * Fake Reorderable scope that invokes the drag callbacks immediately
     * so we can verify haptic feedback is triggered.
     */
    private class TestReorderableScope : sh.calvin.reorderable.ReorderableCollectionItemScope {
        override fun Modifier.draggableHandle(
            enabled: Boolean,
            interactionSource: MutableInteractionSource?,
            onDragStarted: (startedPosition: Offset) -> Unit,
            onDragStopped: () -> Unit,
            dragGestureDetector: sh.calvin.reorderable.DragGestureDetector,
        ): Modifier {
            // Immediately invoke callbacks to simulate a quick drag start/stop.
            onDragStarted(Offset.Zero)
            onDragStopped()
            return this
        }

        override fun Modifier.longPressDraggableHandle(
            enabled: Boolean,
            interactionSource: MutableInteractionSource?,
            onDragStarted: (startedPosition: Offset) -> Unit,
            onDragStopped: () -> Unit,
        ): Modifier {
            onDragStarted(Offset.Zero)
            onDragStopped()
            return this
        }
    }

    @Test
    fun `renders drag handle button and icon`() =
        runComposeUiTest {
            val haptic = RecordingHaptic()
            setContent {
                CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                    DestinationSheetFavoriteListItemDragHandle(
                        draggableScope = TestReorderableScope(),
                    )
                }
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG, useUnmergedTree = true)
                .assertIsDisplayed()
                .assertIsEnabled()
                .assertHasClickAction()

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DRAG_ICON_TAG, useUnmergedTree = true)
                .assertIsDisplayed()
        }

    @Test
    fun `drag callbacks trigger haptic feedback start and end`() =
        runComposeUiTest {
            val haptic = RecordingHaptic()
            setContent {
                CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                    DestinationSheetFavoriteListItemDragHandle(
                        draggableScope = TestReorderableScope(),
                    )
                }
            }

            waitForIdle()
            assertEquals(
                listOf(
                    HapticFeedbackType.GestureThresholdActivate,
                    HapticFeedbackType.GestureEnd,
                ),
                haptic.calls,
            )
        }

    @Test
    fun `clicking the handle is possible (no-op onClick)`() =
        runComposeUiTest {
            val haptic = RecordingHaptic()
            setContent {
                CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                    DestinationSheetFavoriteListItemDragHandle(
                        draggableScope = TestReorderableScope(),
                    )
                }
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG)
                .assertIsDisplayed()
                .performClick() // no crash, no state change expected
        }
}
