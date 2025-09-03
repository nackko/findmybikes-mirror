/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Created on Sept 03, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.location_template
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class FindStatusBarTest {
    @Test
    fun `renders empty text when status is null`() =
        runComposeUiTest {
            setContent {
                FindMyBikesTheme {
                    FindStatusBar(statusText = null)
                }
            }

            onNodeWithTag(FIND_STATUS_BAR_TAG)
                .assertIsDisplayed()
                .assertTextEquals("") // empty when null
        }

    @Test
    fun `Compounded uses its template parameter (location_template)`() =
        runComposeUiTest {
            setContent {
                FindMyBikesTheme {
                    FindStatusBar(
                        statusText =
                            StatusText.Compounded(
                                template = Res.string.location_template, // "in %1\$s, %2\$s"
                                args = listOf("Mtl", "QC"),
                            ),
                    )
                }
            }

            onNodeWithTag(FIND_STATUS_BAR_TAG)
                .assertIsDisplayed()
                .assertTextEquals("in Mtl, QC")
        }

    @Test
    fun `Compounded default template formats args and treats nulls as empty`() =
        runComposeUiTest {
            setContent {
                FindMyBikesTheme {
                    FindStatusBar(
                        statusText =
                            StatusText.Compounded(
                                // default template: "%1$s%2$s ago from citybik.es %3$s"
                                args = listOf("5 min", "", null),
                            ),
                    )
                }
            }

            onNodeWithTag(FIND_STATUS_BAR_TAG)
                .assertIsDisplayed()
                .assertTextEquals("5 min ago from citybik.es ")
        }
}
