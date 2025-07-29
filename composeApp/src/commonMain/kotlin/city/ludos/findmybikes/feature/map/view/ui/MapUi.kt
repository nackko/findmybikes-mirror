/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 22, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map.view.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.map.MapController
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl.DARK
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl.LIGHT
import city.ludos.findmybikes.core.map.ui.MapView
import city.ludos.findmybikes.feature.map.view.MapViewModel
import findmybikes.composeapp.generated.resources.Res
import org.koin.mp.KoinPlatform.getKoin

@KoverExclude
@Composable
internal fun FindMapView(modifier: Modifier = Modifier) {
    val viewModel: MapViewModel =
        viewModel {
            MapViewModel(
                getMobilityNetworkStatusFlowUseCase = getKoin().get(),
                getMarkerStylingUseCase = getKoin().get(),
                getTripOriginStationFlowUseCase = getKoin().get(),
                getTabSelectionFlowUseCase = getKoin().get(),
                getTripDestinationFlowUseCase = getKoin().get(),
            )
        }

    val uiState by viewModel.uiState.collectAsState()

    val isDarkTheme = isSystemInDarkTheme()

    var mapController by remember { mutableStateOf<MapController?>(null) }

    LaunchedEffect(isDarkTheme, mapController) {
        mapController?.setStyle(
            styleUrl = if (isDarkTheme) DARK else LIGHT,
        )
    }

    LaunchedEffect(uiState.styledMarkerList, mapController) {
        mapController?.setMarkerList(
            styledMarkerList = uiState.styledMarkerList,
        )
    }

    LaunchedEffect(uiState.tripOriginStation, mapController) {
        uiState.tripOriginStation?.let { tripOriginStation ->
            val iconBytes: ByteArray = Res.readBytes(path = ORIGIN_STATION_ICON_PATH)

            mapController?.setTripStepMarker(
                step = tripOriginStation,
                iconData = iconBytes,
            )
            mapController?.animateToFrameWithUserLocation(
                toFrame = tripOriginStation.coordinates,
                animationDurationMillis = CAMERA_ANIMATION_DURATION_MILLIS,
                paddingPx = CAMERA_FRAME_PADDING_PX,
            )
        }
    }

    LaunchedEffect(uiState.tripDestination, mapController) {
        uiState.tripDestination?.let { tripDestination ->
            val iconBytes: ByteArray = Res.readBytes(path = DESTINATION_ICON_PATH)

            mapController?.setTripStepMarker(
                step = tripDestination,
                iconData = iconBytes,
            )
        }
    }

    MapUi(
        onMapReady = { controller ->
            mapController = controller
            viewModel.onMapReady(isDarkTheme = isDarkTheme)
        },
        modifier = modifier,
    )
}

@Composable
internal fun MapUi(
    onMapReady: (MapController) -> Unit,
    modifier: Modifier = Modifier,
) {
    MapView(
        modifier = modifier,
    ) { controller ->
        onMapReady(controller)
    }
}

private const val ORIGIN_STATION_ICON_PATH = "files/icon_pin_a_black.png"
private const val DESTINATION_ICON_PATH = "files/icon_pin_search_black.png"
private const val CAMERA_FRAME_PADDING_PX = 200
private const val CAMERA_ANIMATION_DURATION_MILLIS = 1000
