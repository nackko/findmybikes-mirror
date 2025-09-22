/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 28, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originrecap.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import city.ludos.findmybikes.feature.originrecap.ui.component.TripOriginRecapInfo
import city.ludos.findmybikes.feature.originrecap.ui.component.TripOriginRecapOriginIcon
import city.ludos.findmybikes.feature.originrecap.view.OriginRecapViewModel
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.mp.KoinPlatform.getKoin

@KoverExclude
@Composable
fun TripOriginRecapView(modifier: Modifier = Modifier) {
    val viewModel: OriginRecapViewModel =
        viewModel {
            OriginRecapViewModel(
                getTripOriginStationFlowUseCase = getKoin().get(),
                getTripOriginRecapStylingUseCase = getKoin().get(),
                getStationStatusByIdFlowUseCase = getKoin().get(),
            )
        }

    val uiState by viewModel.uiState.collectAsState()

    with(uiState) {
        TripOriginRecapUi(
            tripOriginName = name,
            vehicleCount = vehicleCount,
            vehicleCountColor = vehicleCountColor,
            isProgressIndicatorVisible = isProgressIndicatorVisible,
            modifier = modifier,
        )
    }
}

@Composable
fun TripOriginRecapUi(
    isProgressIndicatorVisible: Boolean,
    tripOriginName: String,
    vehicleCount: Int,
    vehicleCountColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .testTag(ROW_TAG),
        verticalAlignment = CenterVertically,
    ) {
        TripOriginRecapOriginIcon(
            modifier =
                Modifier
                    .testTag(tag = ICON_TAG),
        )
        TripOriginRecapInfo(
            isProgressIndicatorVisible = isProgressIndicatorVisible,
            tripOriginName = tripOriginName,
            vehicleCount = vehicleCount,
            vehicleCountColor = vehicleCountColor,
            modifier =
                Modifier
                    .testTag(tag = INFO_TAG),
        )
    }
}

@KoverExclude
@Preview
@Composable
private fun OriginRecapUiPreview() {
    FindMyBikesTheme(darkTheme = true) {
        TripOriginRecapUi(
            tripOriginName = "this is a station long name",
            vehicleCount = 16,
            isProgressIndicatorVisible = false,
            vehicleCountColor = Color.Magenta,
        )
    }
}

internal const val ROW_TAG = "TripOriginRecap:Row"
internal const val ICON_TAG = "TripOriginRecap:Icon"
internal const val INFO_TAG = "TripOriginRecap:Info"
