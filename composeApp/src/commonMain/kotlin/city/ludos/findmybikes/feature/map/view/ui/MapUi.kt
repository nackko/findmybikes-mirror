/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 22, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map.view.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection.Ltr
import androidx.lifecycle.viewmodel.compose.viewModel
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.design.layout.Padding.Small
import city.ludos.findmybikes.core.map.MapController
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl.DARK
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl.LIGHT
import city.ludos.findmybikes.core.map.ui.MapView
import city.ludos.findmybikes.feature.map.domain.entity.toDirectionalCameraPadding
import city.ludos.findmybikes.feature.map.view.MapUiEvent
import city.ludos.findmybikes.feature.map.view.MapViewModel
import city.ludos.findmybikes.feature.triprecap.ui.TripRecapView
import findmybikes.composeapp.generated.resources.Res
import org.koin.mp.KoinPlatform.getKoin

@KoverExclude
@Composable
internal fun FindMapView(modifier: Modifier = Modifier) {
    val viewModel: MapViewModel =
        viewModel {
            MapViewModel(
                getCurrentMobilityNetworkStationListFlowUseCase = getKoin().get(),
                getMarkerStylingUseCase = getKoin().get(),
                getTripFlowUseCase = getKoin().get(),
                getTabSelectionFlowUseCase = getKoin().get(),
                getTripDestinationFlowUseCase = getKoin().get(),
                isFavoriteDestinationFlowUseCase = getKoin().get(),
                getCurrentMobilityNetworkIdUseCase = getKoin().get(),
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

    LaunchedEffect(uiState.circleMarkerInfoList, mapController) {
        mapController?.setCircleMarkerList(
            circleMarkerInfoList = uiState.circleMarkerInfoList,
        )
    }

    LaunchedEffect(uiState.tripStepMarkerInfoList, mapController) {
        if (uiState.tripStepMarkerInfoList.isNotEmpty()) {
            mapController?.setTripStepMarkerList(
                tripStepMarkerList =
                    uiState.tripStepMarkerInfoList
                        .map { viewModelTripStepMarkerInfo ->
                            viewModelTripStepMarkerInfo
                                .copy(
                                    iconData = Res.readBytes(path = viewModelTripStepMarkerInfo.iconResourcePath),
                                )
                        },
            )
        }
    }

    val layoutDirection = LocalLayoutDirection.current

    LaunchedEffect(viewModel.uiEventChannel, mapController) {
        viewModel.uiEventChannel.collect { event ->
            when (event) {
                is MapUiEvent.FrameUserAndCoordinates -> {
                    mapController?.animateToFrameWithUserLocation(
                        toFrame = event.toFrame,
                        animationDurationMillis = CAMERA_ANIMATION_DURATION_MILLIS,
                        paddings = event.cameraPadding.toDirectionalCameraPadding(isLeftToRight = layoutDirection == Ltr),
                    )
                }
                is MapUiEvent.FrameCoordinates -> {
                    mapController?.animateToFrame(
                        coordinateListToFrame = event.coordinateList,
                        animationDurationMillis = CAMERA_ANIMATION_DURATION_MILLIS,
                        paddings = event.cameraPadding.toDirectionalCameraPadding(isLeftToRight = layoutDirection == Ltr),
                    )
                }
            }
        }
    }

    MapUi(
        onMapReady = { controller ->
            mapController = controller
            viewModel.onMapReady(isDarkTheme = isDarkTheme)
        },
        isTripRecapVisible = uiState.isTripRecapVisible,
        modifier = modifier,
    )
}

@Composable
internal fun MapUi(
    modifier: Modifier = Modifier,
    isTripRecapVisible: Boolean,
    onMapReady: (MapController) -> Unit,
) {
    Box(
        contentAlignment = Alignment.BottomEnd,
        modifier =
            modifier
                .fillMaxSize(),
    ) {
        MapView(
            modifier =
                modifier
                    .fillMaxSize(),
        ) { controller ->
            onMapReady(controller)
        }

        AnimatedVisibility(
            visible = isTripRecapVisible,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            TripRecapView(
                modifier =
                    Modifier
                        .padding(
                            end = Small.Xs,
                            bottom = Small.Xs,
                        ),
            )
        }
    }
}

private const val CAMERA_ANIMATION_DURATION_MILLIS = 2000
