/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on September 12, 2025 by nackko. (updated for textAlpha animation + edit mode)
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.text.style.TextAlign
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class DestinationSheetFavoriteListItemNameTest {
    @Test
    fun `renders name text with default test tag`() =
        runComposeUiTest {
            setContent {
                DestinationSheetFavoriteListItemName(
                    text = "Home",
                    isEditMode = false,
                    onTextChange = {},
                    onEditDone = {},
                    textAlign = TextAlign.Center,
                    textAlpha = 1f,
                    staticTextAlpha = false,
                    maxLineCount = 1,
                )
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_NAME_TAG)
                .assertIsDisplayed()
                .assertTextEquals("Home")
        }

    @Test
    fun `recomposition updates displayed text`() =
        runComposeUiTest {
            val label = mutableStateOf("Home")

            setContent {
                DestinationSheetFavoriteListItemName(
                    text = label.value,
                    isEditMode = false,
                    onTextChange = {},
                    onEditDone = {},
                    textAlign = TextAlign.Left,
                    textAlpha = 1f,
                    staticTextAlpha = false,
                    maxLineCount = 1,
                )
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_NAME_TAG).assertTextEquals("Home")

            runOnIdle { label.value = "Work" }
            waitForIdle()

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_NAME_TAG).assertTextEquals("Work")
        }

    @Test
    fun `changing textAlpha keeps node present (animates via alpha)`() =
        runComposeUiTest {
            val alpha = mutableStateOf(1f)

            setContent {
                DestinationSheetFavoriteListItemName(
                    text = "Home",
                    isEditMode = false,
                    onTextChange = {},
                    onEditDone = {},
                    textAlign = TextAlign.Center,
                    textAlpha = alpha.value,
                    staticTextAlpha = false,
                    maxLineCount = 1,
                )
            }

            // Present at start
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_NAME_TAG)
                .assertIsDisplayed()
                .assertTextEquals("Home")

            // Fade out -> node still exists
            runOnIdle { alpha.value = 0f }
            waitForIdle()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_NAME_TAG)
                .assertIsDisplayed()
                .assertTextEquals("Home")

            // Fade back in
            runOnIdle { alpha.value = 1f }
            waitForIdle()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_NAME_TAG)
                .assertIsDisplayed()
                .assertTextEquals("Home")
        }

    @Test
    fun `edit mode shows text field and replaces text (onTextChange receives new text)`() =
        runComposeUiTest {
            val label = mutableStateOf("Home")
            val isEdit = mutableStateOf(false)
            var lastChanged: String? = null

            setContent {
                DestinationSheetFavoriteListItemName(
                    text = label.value,
                    isEditMode = isEdit.value,
                    onTextChange = { txt ->
                        lastChanged = txt
                        label.value = txt
                    },
                    onEditDone = {},
                    textAlign = TextAlign.Center,
                    textAlpha = 1f,
                    staticTextAlpha = true,
                    maxLineCount = 1,
                )
            }

            // Enter edit mode: BasicTextField shows current text (selected)
            runOnIdle { isEdit.value = true }
            waitForIdle()
            onNodeWithText("Home").assertIsDisplayed()

            // Typing replaces the selected text
            onNodeWithText("Home").performTextInput(" Sweet")
            waitForIdle()

            assertEquals(" Sweet", lastChanged)
            onNodeWithText(" Sweet").assertIsDisplayed()

            // Exit edit mode renders Text with updated value
            runOnIdle { isEdit.value = false }
            waitForIdle()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_NAME_TAG)
                .assertIsDisplayed()
                .assertTextEquals(" Sweet")
        }
}
