/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on September 12, 2025 by nackko. (updated for edit/discard/confirm state & new callbacks)
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import city.ludos.findmybikes.feature.destinationsheet.ui.FavoriteUiModel
import sh.calvin.reorderable.DragGestureDetector
import sh.calvin.reorderable.ReorderableCollectionItemScope
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

// The library scope is a marker scope; a trivial object is enough for tests.
private object DummyReorderableScope : ReorderableCollectionItemScope {
    override fun Modifier.draggableHandle(
        enabled: Boolean,
        interactionSource: MutableInteractionSource?,
        onDragStarted: (Offset) -> Unit,
        onDragStopped: () -> Unit,
        dragGestureDetector: DragGestureDetector,
    ): Modifier = this

    override fun Modifier.longPressDraggableHandle(
        enabled: Boolean,
        interactionSource: MutableInteractionSource?,
        onDragStarted: (Offset) -> Unit,
        onDragStopped: () -> Unit,
    ): Modifier = this
}

@OptIn(ExperimentalTestApi::class)
class DestinationSheetFavoriteListItemTest {
    private fun baseFav(
        id: String,
        name: String,
        // Defaults match the “ready to edit” state in edit-mode
        isEditButtonVisible: Boolean = true,
        isEditButtonEnable: Boolean = true,
        isDeleteButtonVisible: Boolean = true,
        isDeleteButtonEnable: Boolean = true,
        isDragHandleVisible: Boolean = true,
        isConfirmButtonVisible: Boolean = false,
        isDiscardButtonVisible: Boolean = false,
        nameAlpha: Float = 1f,
    ) = FavoriteUiModel(
        id = id,
        name = name,
        isEditButtonVisible = isEditButtonVisible,
        isEditButtonEnable = isEditButtonEnable,
        isDeleteButtonVisible = isDeleteButtonVisible,
        isDeleteButtonEnable = isDeleteButtonEnable,
        isDragHandleVisible = isDragHandleVisible,
        isConfirmButtonVisible = isConfirmButtonVisible,
        isDiscardButtonVisible = isDiscardButtonVisible,
        nameAlpha = nameAlpha,
    )

    @Test
    fun `renders root row and name when not in edit mode`() =
        runComposeUiTest {
            val fav = baseFav(id = "fav-1", name = "Home")
            setContent {
                DestinationSheetFavoriteListItem(
                    favorite = fav,
                    isFavoriteListInEditMode = false,
                    draggableScope = DummyReorderableScope,
                    onFavoriteClick = {},
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = { _ -> },
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                    modifier = Modifier.testTag(DESTINATION_FAVORITE_ITEM_ROW_TAG),
                )
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_ROW_TAG, useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_NAME_TAG, useUnmergedTree = true).assertIsDisplayed()

            // Side controls hidden (AnimatedVisibility false)
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_START_CONTROLS_TAG, useUnmergedTree = true).assertIsNotDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_END_CONTROLS_TAG, useUnmergedTree = true).assertIsNotDisplayed()

            // Drag handle is inside END controls, so it should not exist at all when not in edit-mode
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG, useUnmergedTree = true).assertDoesNotExist()
            // Generic control buttons do not exist either
            onAllNodesWithTag(DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG, useUnmergedTree = true)
                .assertCountEquals(0)
        }

    @Test
    fun `click row calls onFavoriteClick when not in edit mode`() =
        runComposeUiTest {
            val fav = baseFav(id = "fav-2", name = "Work")
            var clicked: FavoriteId? = null

            setContent {
                DestinationSheetFavoriteListItem(
                    favorite = fav,
                    isFavoriteListInEditMode = false,
                    draggableScope = DummyReorderableScope,
                    onFavoriteClick = { clicked = it },
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = { _ -> },
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                )
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_ROW_TAG).assertIsDisplayed().performClick()
            assertEquals("fav-2", clicked)
        }

    @Test
    fun `click row does nothing in edit mode`() =
        runComposeUiTest {
            val fav = baseFav(id = "fav-3", name = "Gym")
            var clicked: FavoriteId? = null

            setContent {
                DestinationSheetFavoriteListItem(
                    favorite = fav,
                    isFavoriteListInEditMode = true,
                    draggableScope = DummyReorderableScope,
                    onFavoriteClick = { clicked = it },
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = { _ -> },
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                )
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_ROW_TAG).assertIsDisplayed().performClick()
            assertNull(clicked, "Row clicks should be disabled while in edit mode")
        }

    @Test
    fun `edit mode shows side controls with two control buttons (delete, edit) and drag handle`() =
        runComposeUiTest {
            val fav = baseFav(id = "fav-4", name = "Library")

            setContent {
                DestinationSheetFavoriteListItem(
                    favorite = fav,
                    isFavoriteListInEditMode = true,
                    draggableScope = DummyReorderableScope,
                    onFavoriteClick = {},
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = { _ -> },
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                )
            }

            // AnimatedVisibility content should appear
            waitForIdle()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_START_CONTROLS_TAG, useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_END_CONTROLS_TAG, useUnmergedTree = true).assertIsDisplayed()

            // Two generic control buttons visible in the start slot (Delete + Edit)
            onAllNodesWithTag(DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG, useUnmergedTree = true)
                .assertCountEquals(2)

            // Drag handle visible in end slot
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG, useUnmergedTree = true).assertIsDisplayed()
        }

    @Test
    fun `editing-this-item state swaps to (confirm, discard) and hides drag handle`() =
        runComposeUiTest {
            // Simulate the UI state when this item is being edited
            val fav =
                baseFav(
                    id = "fav-6",
                    name = "Office",
                    isEditButtonVisible = false,
                    isDeleteButtonVisible = false,
                    isConfirmButtonVisible = true,
                    isDiscardButtonVisible = true,
                    isDragHandleVisible = false,
                )

            setContent {
                DestinationSheetFavoriteListItem(
                    favorite = fav,
                    isFavoriteListInEditMode = true,
                    draggableScope = DummyReorderableScope,
                    onFavoriteClick = {},
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = { _ -> },
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                )
            }

            // Let AnimatedVisibility + tweens finish
            waitForIdle()
            mainClock.advanceTimeBy(400)

            // Start controls are visible (confirm + discard showing)
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_START_CONTROLS_TAG, useUnmergedTree = true)
                .assertIsDisplayed()

            // End controls area is not displayed since drag handle is hidden
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_END_CONTROLS_TAG, useUnmergedTree = true)
                .assertIsNotDisplayed()

            // Two generic control buttons (Confirm + Discard) are visible
            onAllNodesWithTag(DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG, useUnmergedTree = true)
                .assertCountEquals(2)

            // Drag handle is hidden in this state
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG, useUnmergedTree = true)
                .assertDoesNotExist()
        }

    @Test
    fun `toggling edit mode shows and hides side controls`() =
        runComposeUiTest {
            val fav = baseFav(id = "fav-5", name = "Cafe")
            val edit = mutableStateOf(false)

            setContent {
                DestinationSheetFavoriteListItem(
                    favorite = fav,
                    isFavoriteListInEditMode = edit.value,
                    draggableScope = DummyReorderableScope,
                    onFavoriteClick = {},
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = { _ -> },
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                )
            }

            // Initially hidden
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_START_CONTROLS_TAG, useUnmergedTree = true).assertIsNotDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_END_CONTROLS_TAG, useUnmergedTree = true).assertIsNotDisplayed()

            // Turn on edit mode -> controls appear (with two control buttons + drag handle)
            runOnIdle { edit.value = true }
            mainClock.advanceTimeBy(400) // let animations finish
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_START_CONTROLS_TAG, useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_END_CONTROLS_TAG, useUnmergedTree = true).assertIsDisplayed()
            onAllNodesWithTag(DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG, useUnmergedTree = true)
                .assertCountEquals(2)
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG, useUnmergedTree = true).assertIsDisplayed()

            // Turn off edit mode -> controls disappear
            runOnIdle { edit.value = false }
            mainClock.advanceTimeBy(400)
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_START_CONTROLS_TAG, useUnmergedTree = true).assertIsNotDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_END_CONTROLS_TAG, useUnmergedTree = true).assertIsNotDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG, useUnmergedTree = true).assertDoesNotExist()
            onAllNodesWithTag(DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG, useUnmergedTree = true)
                .assertCountEquals(0)
        }
}
