/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025
 *
 * Created on Sept 03, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class FindTopAppBarSubtitleTest {
    @Test
    fun `renders subtitle when city and country provided`() =
        runComposeUiTest {
            setContent {
                FindMyBikesTheme {
                    FindTopAppBarSubtitle(city = "Mtl", country = "QC")
                }
            }

            onNodeWithTag(FIND_TOP_APP_BAR_SUBTITLE_TAG)
                .assertIsDisplayed()
                .assertTextEquals("in Mtl, QC") // from location_template: "in %1$s, %2$s"
        }

    @Test
    fun `does NOT render when city is null`() =
        runComposeUiTest {
            setContent {
                FindMyBikesTheme {
                    FindTopAppBarSubtitle(city = null, country = "QC")
                }
            }

            onNodeWithTag(FIND_TOP_APP_BAR_SUBTITLE_TAG).assertDoesNotExist()
        }

    @Test
    fun `does NOT render when country is null`() =
        runComposeUiTest {
            setContent {
                FindMyBikesTheme {
                    FindTopAppBarSubtitle(city = "Mtl", country = null)
                }
            }

            onNodeWithTag(FIND_TOP_APP_BAR_SUBTITLE_TAG).assertDoesNotExist()
        }
}
