/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 31, 2025 by nackko.
 */

@file:Suppress("UnusedMaterial3ScaffoldPaddingParameter")

package city.ludos.findmybikes.feature.triprecap.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.End
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import city.ludos.findmybikes.core.design.graphic.Icons
import city.ludos.findmybikes.core.design.layout.Padding.Small
import city.ludos.findmybikes.core.design.layout.Size
import city.ludos.findmybikes.feature.triprecap.ui.TripUiModel
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.trip_recap_first_leg_directions
import findmybikes.composeapp.generated.resources.trip_recap_second_leg_directions
import findmybikes.composeapp.generated.resources.trip_recap_third_leg_directions
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun TripRecapCard(
    tripUiModel: TripUiModel,
    onDirectionsFirstLeg: () -> Unit,
    onDirectionsSecondLeg: () -> Unit,
    onDirectionsThirdLeg: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier =
            modifier
                .testTag(tag = CARD_TEST_TAG)
                .wrapContentWidth()
                .padding(
                    start = Small.Xxs,
                    end = Small.S,
                    top = Small.S,
                    bottom = Small.Xxs,
                ),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = CARD_ELEVATION),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        with(tripUiModel) {
            Column(
                modifier =
                    Modifier
                        .testTag(tag = COLUMN_TEST_TAG)
                        .padding(vertical = Small.Xs)
                        .width(IntrinsicSize.Min),
            ) {
                val firstLegEndIconPainter =
                    if (isDestinationFirstLegEnd == true) {
                        painterResource(resource = Icons.Pin.Search.default)
                    } else {
                        painterResource(resource = Icons.Pin.Origin.inverse)
                    }

                val isFirstRowVisible =
                    firstLegWalkDuration != null &&
                        firstLegStartIconContentDescriptionResource != null &&
                        firstLegEndIconContentDescriptionResource != null

                val isSecondRowVisible =
                    secondLegBikeDuration != null &&
                        secondLegStartIconContentDescriptionResource != null &&
                        secondLegEndIconContentDescriptionResource != null

                val isThirdRowVisible =
                    thirdLegWalkDuration != null &&
                        thirdLegStartIconContentDescriptionResource != null &&
                        thirdLegEndIconContentDescriptionResource != null

                if (isFirstRowVisible) {
                    TripRecapDetailRow(
                        startIconPainter = painterResource(resource = Icons.Directions.myLocation),
                        startIconContentDescription = stringResource(resource = firstLegStartIconContentDescriptionResource),
                        directionsIconPainter = painterResource(resource = Icons.Directions.walking),
                        endIconPainter = firstLegEndIconPainter,
                        endIconContentDescription = stringResource(resource = firstLegEndIconContentDescriptionResource),
                        durationString = firstLegWalkDuration,
                        onDirectionsClick = onDirectionsFirstLeg,
                        directionsButtonContentDescription = stringResource(resource = Res.string.trip_recap_first_leg_directions),
                        modifier =
                            Modifier
                                .testTag(tag = FIRST_LEG_ROW_TEST_TAG),
                    )

                    Spacer(
                        modifier =
                            Modifier
                                .testTag(tag = FIRST_LEG_SPACER_TEST_TAG)
                                .height(Size.Small.Xs),
                    )
                }

                if (isSecondRowVisible) {
                    TripRecapDetailRow(
                        startIconPainter = painterResource(resource = Icons.Pin.Origin.inverse),
                        startIconContentDescription = stringResource(resource = secondLegStartIconContentDescriptionResource),
                        directionsIconPainter = painterResource(resource = Icons.Directions.biking),
                        endIconPainter = painterResource(resource = Icons.Pin.Destination.inverse),
                        endIconContentDescription = stringResource(resource = secondLegEndIconContentDescriptionResource),
                        durationString = secondLegBikeDuration,
                        onDirectionsClick = onDirectionsSecondLeg,
                        isDurationStringBold = true,
                        directionsButtonContentDescription = stringResource(resource = Res.string.trip_recap_second_leg_directions),
                        modifier =
                            Modifier
                                .testTag(tag = SECOND_LEG_ROW_TEST_TAG),
                    )

                    Spacer(
                        modifier =
                            Modifier
                                .testTag(tag = SECOND_LEG_SPACER_TEST_TAG)
                                .height(Size.Small.Xs),
                    )
                }

                if (isThirdRowVisible) {
                    TripRecapDetailRow(
                        startIconPainter = painterResource(resource = Icons.Pin.Destination.inverse),
                        startIconContentDescription = stringResource(resource = thirdLegStartIconContentDescriptionResource),
                        directionsIconPainter = painterResource(resource = Icons.Directions.walking),
                        endIconPainter =
                            painterResource(
                                resource = if (isDestinationFavorite) Icons.Pin.Favorite.default else Icons.Pin.Search.default,
                            ),
                        endIconContentDescription = stringResource(resource = thirdLegEndIconContentDescriptionResource),
                        durationString = thirdLegWalkDuration,
                        onDirectionsClick = onDirectionsThirdLeg,
                        directionsButtonContentDescription = stringResource(resource = Res.string.trip_recap_third_leg_directions),
                        modifier =
                            Modifier
                                .testTag(tag = THIRD_LEG_ROW_TEST_TAG),
                    )

                    Spacer(
                        modifier =
                            Modifier
                                .testTag(tag = THIRD_LEG_SPACER_TEST_TAG)
                                .height(Size.Small.S),
                    )
                }

                if (totalDuration != null) {
                    HorizontalDivider(
                        thickness = SUM_DIVIDER_THICKNESS,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = SUM_DIVIDER_ALPHA),
                        modifier =
                            Modifier
                                .testTag(tag = TOTAL_DURATION_DIVIDER_TEST_TAG)
                                .fillMaxWidth()
                                .align(Alignment.Start)
                                .padding(vertical = Small.Xxs)
                                .padding(horizontal = Small.Xs),
                    )

                    Spacer(
                        modifier =
                            Modifier
                                .testTag(tag = TOTAL_DURATION_SPACER_TEST_TAG)
                                .height(Size.Small.M),
                    )

                    TripRecapTotalDurationText(
                        text = totalDuration,
                        modifier =
                            Modifier
                                .testTag(tag = TOTAL_DURATION_TEST_TAG)
                                .align(End),
                    )
                }
            }
        }
    }
}

internal const val CARD_TEST_TAG = "TripRecapCard:Card"
internal const val COLUMN_TEST_TAG = "TripRecapCard:Column"
internal const val FIRST_LEG_ROW_TEST_TAG = "TripRecapCard:FirstLegRow"
internal const val FIRST_LEG_SPACER_TEST_TAG = "TripRecapCard:FirstLegSpacer"
internal const val SECOND_LEG_ROW_TEST_TAG = "TripRecapCard:SecondLegRow"
internal const val SECOND_LEG_SPACER_TEST_TAG = "TripRecapCard:SecondLegSpacer"
internal const val THIRD_LEG_ROW_TEST_TAG = "TripRecapCard:ThirdLegRow"
internal const val THIRD_LEG_SPACER_TEST_TAG = "TripRecapCard:ThirdLegSpacer"
internal const val TOTAL_DURATION_TEST_TAG = "TripRecapCard:TotalDuration"
internal const val TOTAL_DURATION_DIVIDER_TEST_TAG = "TripRecapCard:TotalDurationDivider"
internal const val TOTAL_DURATION_SPACER_TEST_TAG = "TripRecapCard:TotalDurationSpacer"

private val CARD_ELEVATION = 6.dp
private val SUM_DIVIDER_THICKNESS = 3.dp
private const val SUM_DIVIDER_ALPHA = 0.1f
