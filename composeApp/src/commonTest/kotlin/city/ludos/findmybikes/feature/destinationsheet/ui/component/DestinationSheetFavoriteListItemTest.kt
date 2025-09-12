/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 12, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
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
    @Test
    fun `renders root row and name when not in edit mode`() =
        runComposeUiTest {
            val fav = FavoriteUiModel(id = "fav-1", name = "Home")
            setContent {
                DestinationSheetFavoriteListItem(
                    favorite = fav,
                    isFavoriteListInEditMode = false,
                    draggableScope = DummyReorderableScope,
                    onFavoriteClick = {},
                    modifier = Modifier.testTag(DESTINATION_FAVORITE_ITEM_ROW_TAG),
                )
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_ROW_TAG, useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_NAME_TAG, useUnmergedTree = true).assertIsDisplayed()

            // Side controls should be hidden when not in edit mode
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_START_CONTROLS_TAG, useUnmergedTree = true).assertIsNotDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_END_CONTROLS_TAG, useUnmergedTree = true).assertIsNotDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG, useUnmergedTree = true).assertDoesNotExist()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DELETE_BUTTON_TAG, useUnmergedTree = true).assertDoesNotExist()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_EDIT_BUTTON_TAG, useUnmergedTree = true).assertDoesNotExist()
        }

    @Test
    fun `click row calls onFavoriteClick when not in edit mode`() =
        runComposeUiTest {
            val fav = FavoriteUiModel(id = "fav-2", name = "Work")
            var clicked: FavoriteId? = null

            setContent {
                DestinationSheetFavoriteListItem(
                    favorite = fav,
                    isFavoriteListInEditMode = false,
                    draggableScope = DummyReorderableScope,
                    onFavoriteClick = { clicked = it },
                )
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_ROW_TAG).assertIsDisplayed().performClick()
            assertEquals("fav-2", clicked)
        }

    @Test
    fun `click row does nothing in edit mode`() =
        runComposeUiTest {
            val fav = FavoriteUiModel(id = "fav-3", name = "Gym")
            var clicked: FavoriteId? = null

            setContent {
                DestinationSheetFavoriteListItem(
                    favorite = fav,
                    isFavoriteListInEditMode = true,
                    draggableScope = DummyReorderableScope,
                    onFavoriteClick = { clicked = it },
                )
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_ROW_TAG).assertIsDisplayed().performClick()
            assertNull(clicked, "Row clicks should be disabled while in edit mode")
        }

    @Test
    fun `edit mode shows start and end controls with delete, edit and drag handle`() =
        runComposeUiTest {
            val fav = FavoriteUiModel(id = "fav-4", name = "Library")

            setContent {
                DestinationSheetFavoriteListItem(
                    favorite = fav,
                    isFavoriteListInEditMode = true,
                    draggableScope = DummyReorderableScope,
                    onFavoriteClick = {},
                )
            }

            // AnimatedVisibility content should appear
            waitForIdle()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_START_CONTROLS_TAG, useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_END_CONTROLS_TAG, useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DELETE_BUTTON_TAG, useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_EDIT_BUTTON_TAG, useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG, useUnmergedTree = true).assertIsDisplayed()
        }

    @Test
    fun `toggling edit mode shows and hides side controls`() =
        runComposeUiTest {
            val fav = FavoriteUiModel(id = "fav-5", name = "Cafe")
            val edit = mutableStateOf(false)

            setContent {
                DestinationSheetFavoriteListItem(
                    favorite = fav,
                    isFavoriteListInEditMode = edit.value,
                    draggableScope = DummyReorderableScope,
                    onFavoriteClick = {},
                )
            }

            // Initially hidden
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_START_CONTROLS_TAG, useUnmergedTree = true).assertIsNotDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_END_CONTROLS_TAG, useUnmergedTree = true).assertIsNotDisplayed()

            // Turn on edit mode -> controls appear
            runOnIdle { edit.value = true }
            mainClock.advanceTimeBy(400) // let animations finish
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_START_CONTROLS_TAG, useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_END_CONTROLS_TAG, useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG, useUnmergedTree = true).assertIsDisplayed()

            // Turn off edit mode -> controls disappear
            runOnIdle { edit.value = false }
            mainClock.advanceTimeBy(400)
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_START_CONTROLS_TAG, useUnmergedTree = true).assertIsNotDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_END_CONTROLS_TAG, useUnmergedTree = true).assertIsNotDisplayed()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG, useUnmergedTree = true).assertDoesNotExist()
        }
}
