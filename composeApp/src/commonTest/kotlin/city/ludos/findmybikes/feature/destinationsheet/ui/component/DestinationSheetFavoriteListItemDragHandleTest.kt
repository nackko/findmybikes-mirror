/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on September 12, 2025 by nackko. (updated for isVisible + animations)
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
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
    fun `visible - renders drag handle button and icon`() =
        runComposeUiTest {
            val haptic = RecordingHaptic()
            setContent {
                CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                    DestinationSheetFavoriteListItemDragHandle(
                        isVisible = true,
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
    fun `not visible - handle does not exist and no haptic triggered`() =
        runComposeUiTest {
            val haptic = RecordingHaptic()
            setContent {
                CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                    DestinationSheetFavoriteListItemDragHandle(
                        isVisible = false,
                        draggableScope = TestReorderableScope(),
                    )
                }
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG, useUnmergedTree = true)
                .assertDoesNotExist()

            // Since content isn't composed, the draggable modifier shouldn't run either.
            assertEquals(emptyList(), haptic.calls)
        }

    @Test
    fun `drag callbacks trigger haptic feedback start and end when visible`() =
        runComposeUiTest {
            val haptic = RecordingHaptic()
            setContent {
                CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                    DestinationSheetFavoriteListItemDragHandle(
                        isVisible = true,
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
                        isVisible = true,
                        draggableScope = TestReorderableScope(),
                    )
                }
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG, useUnmergedTree = true)
                .assertIsDisplayed()
                .performClick() // no crash; click action exists
        }

    @Test
    fun `visibility toggles with state - AnimatedVisibility composes and disposes content`() =
        runComposeUiTest {
            val visible = mutableStateOf(false)
            val haptic = RecordingHaptic()

            setContent {
                CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                    DestinationSheetFavoriteListItemDragHandle(
                        isVisible = visible.value,
                        draggableScope = TestReorderableScope(),
                    )
                }
            }

            // Initially hidden
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG, useUnmergedTree = true)
                .assertDoesNotExist()
            assertEquals(emptyList(), haptic.calls)

            // Show -> content composed; callbacks may fire multiple times.
            val beforeFirstShow = haptic.calls.size
            runOnIdle { visible.value = true }
            waitForIdle()

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG, useUnmergedTree = true)
                .assertIsDisplayed()
                .assertIsEnabled()

            val afterFirstShow = haptic.calls.size
            // At least one Activate/End pair should have been added
            kotlin.test.assertTrue(afterFirstShow >= beforeFirstShow + 2)
            assertEquals(HapticFeedbackType.GestureThresholdActivate, haptic.calls[afterFirstShow - 2])
            assertEquals(HapticFeedbackType.GestureEnd, haptic.calls[afterFirstShow - 1])

            // Hide -> content disposed
            runOnIdle { visible.value = false }
            waitForIdle()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG, useUnmergedTree = true)
                .assertDoesNotExist()

            // Show again -> at least one more pair appended
            val beforeSecondShow = haptic.calls.size
            runOnIdle { visible.value = true }
            waitForIdle()

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG, useUnmergedTree = true)
                .assertIsDisplayed()

            val afterSecondShow = haptic.calls.size
            kotlin.test.assertTrue(afterSecondShow >= beforeSecondShow + 2)
            assertEquals(HapticFeedbackType.GestureThresholdActivate, haptic.calls[afterSecondShow - 2])
            assertEquals(HapticFeedbackType.GestureEnd, haptic.calls[afterSecondShow - 1])
        }
}
