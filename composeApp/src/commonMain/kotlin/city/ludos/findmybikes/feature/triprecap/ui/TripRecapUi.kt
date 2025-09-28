/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 31, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.triprecap.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.triprecap.ui.component.TripRecapCard
import city.ludos.findmybikes.feature.triprecap.view.TripRecapViewModel
import org.koin.mp.KoinPlatform.getKoin

@KoverExclude
@Composable
internal fun TripRecapView(modifier: Modifier = Modifier) {
    val viewModel: TripRecapViewModel =
        viewModel {
            TripRecapViewModel(
                getTripFlowUseCase = getKoin().get(),
                openNavigationAppUseCase = getKoin().get(),
                getTripDestinationUseCase = getKoin().get(),
                getCurrentMobilityNetworkDetailsFlowUseCase = getKoin().get(),
                isFavoriteDestinationFlowUseCase = getKoin().get(),
            )
        }

    val uiState by viewModel.uiState.collectAsState()

    TripRecapUi(
        modifier = modifier,
        tripRecapModel = uiState.tripRecap,
        onDirectionsFirstLeg = viewModel::onFirstLegDirectionsClick,
        onDirectionsSecondLeg = viewModel::onTripSecondLegDirectionsClick,
        onDirectionsThirdLeg = viewModel::onTripThirdLegDirectionsClick,
    )
}

@Composable
internal fun TripRecapUi(
    tripRecapModel: TripUiModel,
    onDirectionsFirstLeg: () -> Unit,
    onDirectionsSecondLeg: () -> Unit,
    onDirectionsThirdLeg: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TripRecapCard(
        modifier =
            modifier
                .testTag(tag = TRIP_RECAP_VIEW_TEST_TAG),
        tripUiModel = tripRecapModel,
        onDirectionsFirstLeg = onDirectionsFirstLeg,
        onDirectionsSecondLeg = onDirectionsSecondLeg,
        onDirectionsThirdLeg = onDirectionsThirdLeg,
    )
}

internal const val TRIP_RECAP_VIEW_TEST_TAG = "TripRecapUi:TripRecapCard"
