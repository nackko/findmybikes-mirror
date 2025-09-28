/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 02, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.triprecap.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import city.ludos.findmybikes.feature.triprecap.ui.TripUiModel
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.trip_recap_first_leg_end_destination
import findmybikes.composeapp.generated.resources.trip_recap_first_leg_end_origin_station
import findmybikes.composeapp.generated.resources.trip_recap_first_leg_start
import findmybikes.composeapp.generated.resources.trip_recap_second_leg_end
import findmybikes.composeapp.generated.resources.trip_recap_second_leg_start
import findmybikes.composeapp.generated.resources.trip_recap_third_leg_end
import findmybikes.composeapp.generated.resources.trip_recap_third_leg_start
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TripRecapCardTest {
    private fun makeTripUiModel(
        firstLegWalkDuration: String? = null,
        secondLegBikeDuration: String? = null,
        thirdLegWalkDuration: String? = null,
        totalDuration: String? = null,
        isDestinationFirstLegEnd: Boolean? = null,
    ): TripUiModel =
        TripUiModel(
            firstLegStartIconContentDescriptionResource = Res.string.trip_recap_first_leg_start,
            firstLegWalkDuration = firstLegWalkDuration,
            isDestinationFirstLegEnd = isDestinationFirstLegEnd,
            firstLegEndIconContentDescriptionResource =
                if (isDestinationFirstLegEnd == true) {
                    Res.string.trip_recap_first_leg_end_destination
                } else {
                    Res.string.trip_recap_first_leg_end_origin_station
                },
            secondLegStartIconContentDescriptionResource = Res.string.trip_recap_second_leg_start,
            secondLegBikeDuration = secondLegBikeDuration,
            secondLegEndIconContentDescriptionResource = Res.string.trip_recap_second_leg_end,
            thirdLegStartIconContentDescriptionResource = Res.string.trip_recap_third_leg_start,
            thirdLegWalkDuration = thirdLegWalkDuration,
            thirdLegEndIconContentDescriptionResource = Res.string.trip_recap_third_leg_end,
            totalDuration = totalDuration,
        )

    @Test
    fun `empty model shows card without any leg rows or total duration`() =
        runComposeUiTest {
            setContent {
                MaterialTheme {
                    TripRecapCard(
                        tripUiModel = makeTripUiModel(),
                        onDirectionsFirstLeg = {},
                        onDirectionsSecondLeg = {},
                        onDirectionsThirdLeg = {},
                    )
                }
            }

            onNodeWithTag(TRIP_RECAP_CARD_TEST_TAG).assertIsNotDisplayed()
            onNodeWithTag(FIRST_LEG_ROW_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(FIRST_LEG_SPACER_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(SECOND_LEG_ROW_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(SECOND_LEG_SPACER_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(THIRD_LEG_ROW_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(THIRD_LEG_SPACER_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(TOTAL_DURATION_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(TOTAL_DURATION_DIVIDER_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(TOTAL_DURATION_SPACER_TEST_TAG).assertDoesNotExist()
        }

    @Test
    fun `card shows only first leg with its spacer`() =
        runComposeUiTest {
            setContent {
                MaterialTheme {
                    TripRecapCard(
                        tripUiModel = makeTripUiModel(firstLegWalkDuration = "5m"),
                        onDirectionsFirstLeg = {},
                        onDirectionsSecondLeg = {},
                        onDirectionsThirdLeg = {},
                    )
                }
            }

            onNodeWithTag(TRIP_RECAP_CARD_TEST_TAG).assertIsDisplayed()
            onNodeWithTag(FIRST_LEG_ROW_TEST_TAG).assertIsDisplayed()
            onNodeWithTag(FIRST_LEG_SPACER_TEST_TAG).assertExists()
            onNodeWithTag(SECOND_LEG_ROW_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(SECOND_LEG_SPACER_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(THIRD_LEG_ROW_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(THIRD_LEG_SPACER_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(TOTAL_DURATION_TEST_TAG).assertDoesNotExist()
        }

    @Test
    fun `card shows only second leg with its spacer`() =
        runComposeUiTest {
            setContent {
                MaterialTheme {
                    TripRecapCard(
                        tripUiModel = makeTripUiModel(secondLegBikeDuration = "10m"),
                        onDirectionsFirstLeg = {},
                        onDirectionsSecondLeg = {},
                        onDirectionsThirdLeg = {},
                    )
                }
            }

            onNodeWithTag(TRIP_RECAP_CARD_TEST_TAG).assertIsDisplayed()
            onNodeWithTag(SECOND_LEG_ROW_TEST_TAG).assertIsDisplayed()
            onNodeWithTag(SECOND_LEG_SPACER_TEST_TAG).assertExists()
            onNodeWithTag(FIRST_LEG_ROW_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(FIRST_LEG_SPACER_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(THIRD_LEG_ROW_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(THIRD_LEG_SPACER_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(TOTAL_DURATION_TEST_TAG).assertDoesNotExist()
        }

    @Test
    fun `card shows only third leg with its spacer`() =
        runComposeUiTest {
            setContent {
                MaterialTheme {
                    TripRecapCard(
                        tripUiModel = makeTripUiModel(thirdLegWalkDuration = "7m"),
                        onDirectionsFirstLeg = {},
                        onDirectionsSecondLeg = {},
                        onDirectionsThirdLeg = {},
                    )
                }
            }

            onNodeWithTag(TRIP_RECAP_CARD_TEST_TAG).assertIsDisplayed()
            onNodeWithTag(THIRD_LEG_ROW_TEST_TAG).assertIsDisplayed()
            onNodeWithTag(THIRD_LEG_SPACER_TEST_TAG).assertExists()
            onNodeWithTag(FIRST_LEG_ROW_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(FIRST_LEG_SPACER_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(SECOND_LEG_ROW_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(SECOND_LEG_SPACER_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(TOTAL_DURATION_TEST_TAG).assertDoesNotExist()
        }

    @Test
    fun `all legs and total duration render correctly`() =
        runComposeUiTest {
            setContent {
                MaterialTheme {
                    TripRecapCard(
                        tripUiModel =
                            makeTripUiModel(
                                firstLegWalkDuration = "5m",
                                secondLegBikeDuration = "10m",
                                thirdLegWalkDuration = "7m",
                                totalDuration = "22m",
                                isDestinationFirstLegEnd = true,
                            ),
                        onDirectionsFirstLeg = {},
                        onDirectionsSecondLeg = {},
                        onDirectionsThirdLeg = {},
                    )
                }
            }

            onNodeWithTag(TRIP_RECAP_CARD_TEST_TAG).assertIsDisplayed()
            onNodeWithTag(FIRST_LEG_ROW_TEST_TAG).assertIsDisplayed()
            onNodeWithTag(FIRST_LEG_SPACER_TEST_TAG).assertExists()
            onNodeWithTag(SECOND_LEG_ROW_TEST_TAG).assertIsDisplayed()
            onNodeWithTag(SECOND_LEG_SPACER_TEST_TAG).assertExists()
            onNodeWithTag(THIRD_LEG_ROW_TEST_TAG).assertIsDisplayed()
            onNodeWithTag(THIRD_LEG_SPACER_TEST_TAG).assertExists()
            onNodeWithTag(TOTAL_DURATION_DIVIDER_TEST_TAG).assertIsDisplayed()
            onNodeWithTag(TOTAL_DURATION_SPACER_TEST_TAG).assertExists()
            onNodeWithTag(TOTAL_DURATION_TEST_TAG).assertIsDisplayed()
        }

    @Test
    fun `clicking direction buttons invokes respective callbacks`() =
        runComposeUiTest {
            var firstClicked = false
            var secondClicked = false
            var thirdClicked = false

            setContent {
                MaterialTheme {
                    TripRecapCard(
                        tripUiModel =
                            makeTripUiModel(
                                firstLegWalkDuration = "5m",
                                secondLegBikeDuration = "10m",
                                thirdLegWalkDuration = "7m",
                            ),
                        onDirectionsFirstLeg = { firstClicked = true },
                        onDirectionsSecondLeg = { secondClicked = true },
                        onDirectionsThirdLeg = { thirdClicked = true },
                    )
                }
            }

            onNodeWithContentDescription("First leg walking directions")
                .performClick()
            onNodeWithContentDescription("Second leg biking directions")
                .performClick()
            onNodeWithContentDescription("Third leg walking directions")
                .performClick()

            assertTrue(firstClicked, "Expected first leg directions callback")
            assertTrue(secondClicked, "Expected second leg directions callback")
            assertTrue(thirdClicked, "Expected third leg directions callback")
        }
}
