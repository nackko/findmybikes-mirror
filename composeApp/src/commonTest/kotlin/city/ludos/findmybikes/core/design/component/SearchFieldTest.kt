/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 08, 2026 by nackko.
 */

package city.ludos.findmybikes.core.design.component

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SearchFieldTest {
    @Test
    fun `displays label and initial text`() =
        runComposeUiTest {
            setContent {
                SearchField(
                    state = TextFieldState(initialText = "Berri"),
                    label = "Search",
                    isProgressIndicatorVisible = false,
                    isClearButtonVisible = false,
                    onClearButtonClick = {},
                )
            }

            onNodeWithTag(SEARCH_FIELD_TAG).assertIsDisplayed()
            onNodeWithText("Search").assertIsDisplayed()
            onNodeWithText("Berri").assertIsDisplayed()
        }

    @Test
    fun `typing updates the state`() =
        runComposeUiTest {
            val state = TextFieldState()

            setContent {
                SearchField(
                    state = state,
                    label = "Search",
                    isProgressIndicatorVisible = false,
                    isClearButtonVisible = false,
                    onClearButtonClick = {},
                )
            }

            onNodeWithTag(SEARCH_FIELD_TAG).performTextInput("velo")
            waitForIdle()
            assertEquals("velo", state.text.toString())
        }

    @Test
    fun `progress indicator is shown only when flag is on`() =
        runComposeUiTest {
            setContent {
                SearchField(
                    state = TextFieldState(),
                    label = "Search",
                    isProgressIndicatorVisible = true,
                    isClearButtonVisible = false,
                    onClearButtonClick = {},
                )
            }

            onNodeWithTag(SEARCH_FIELD_PROGRESS_INDICATOR_TAG).assertIsDisplayed()
        }

    @Test
    fun `progress indicator is absent when flag is off`() =
        runComposeUiTest {
            setContent {
                SearchField(
                    state = TextFieldState(),
                    label = "Search",
                    isProgressIndicatorVisible = false,
                    isClearButtonVisible = false,
                    onClearButtonClick = {},
                )
            }

            onNodeWithTag(SEARCH_FIELD_PROGRESS_INDICATOR_TAG).assertDoesNotExist()
        }

    @Test
    fun `clear button click invokes callback`() =
        runComposeUiTest {
            var clearClicked = false

            setContent {
                SearchField(
                    state = TextFieldState(initialText = "Berri"),
                    label = "Search",
                    isProgressIndicatorVisible = false,
                    isClearButtonVisible = true,
                    onClearButtonClick = { clearClicked = true },
                )
            }

            onNodeWithTag(SEARCH_FIELD_CLEAR_BUTTON_TAG).performClick()
            waitForIdle()
            assertTrue(clearClicked)
        }

    @Test
    fun `focus change is reported on click`() =
        runComposeUiTest {
            val focusEvents = mutableListOf<Boolean>()

            setContent {
                SearchField(
                    state = TextFieldState(),
                    label = "Search",
                    isProgressIndicatorVisible = false,
                    isClearButtonVisible = false,
                    onClearButtonClick = {},
                    onFocusChange = { isFocused -> focusEvents.add(isFocused) },
                )
            }

            onNodeWithTag(SEARCH_FIELD_TAG).performClick()
            waitForIdle()
            assertTrue(focusEvents.any { isFocused -> isFocused })
        }

    @Test
    fun `supporting content is rendered`() =
        runComposeUiTest {
            setContent {
                SearchField(
                    state = TextFieldState(),
                    label = "Search",
                    isProgressIndicatorVisible = false,
                    isClearButtonVisible = false,
                    onClearButtonClick = {},
                    supportingContent = {
                        Text(
                            modifier =
                                Modifier
                                    .testTag(tag = "supportingContent"),
                            text = "supporting",
                        )
                    },
                )
            }

            onNodeWithTag("supportingContent").assertIsDisplayed()
        }
}
