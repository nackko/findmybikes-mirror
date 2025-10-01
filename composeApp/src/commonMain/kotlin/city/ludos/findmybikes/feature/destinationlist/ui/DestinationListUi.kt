/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 03, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationlist.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.design.theme.Alpha
import city.ludos.findmybikes.core.design.theme.Colors
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel
import city.ludos.findmybikes.core.domain.list.usecase.InverseOnSurface
import city.ludos.findmybikes.core.domain.list.usecase.IsDarkMode
import city.ludos.findmybikes.core.domain.list.usecase.IsSelected
import city.ludos.findmybikes.core.domain.list.usecase.OnSurface
import city.ludos.findmybikes.core.domain.list.usecase.RowStyling
import city.ludos.findmybikes.core.domain.list.usecase.Surface
import city.ludos.findmybikes.core.list.ui.ListItemUiModel
import city.ludos.findmybikes.core.list.ui.component.StationId
import city.ludos.findmybikes.core.list.view.ListUiEvent
import city.ludos.findmybikes.feature.destinationlist.ui.component.DestinationListContent
import city.ludos.findmybikes.feature.destinationlist.view.DestinationListViewModel
import com.mohamedrejeb.calf.permissions.ExperimentalPermissionsApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.mp.KoinPlatform.getKoin

@OptIn(ExperimentalPermissionsApi::class)
@KoverExclude
@Composable
internal fun DestinationListView(modifier: Modifier = Modifier) {
    val viewModel: DestinationListViewModel =
        viewModel {
            DestinationListViewModel(
                getRowStylingUseCase = getKoin().get(),
                refreshMobilityNetworkStatusUseCase = getKoin().get(),
                setTripDestinationStationUseCase = getKoin().get(),
                getTripDestinationUseCase = getKoin().get(),
                getTripDestinationStationUseCase = getKoin().get(),
                get20BestTripListUseCaseFlow = getKoin().get(),
                getStationStatusByIdFlowUseCase = getKoin().get(),
                getTripOriginStationFlowUseCase = getKoin().get(),
                getCurrentMobilityNetworkIdUseCase = getKoin().get(),
                getFavoriteByIdFlowUseCase = getKoin().get(),
            )
        }

    val uiState by viewModel.uiState.collectAsState()

    with(uiState) {
        DestinationListUi(
            modifier =
                modifier
                    .fillMaxSize(),
            nameHeaderText = uiState.nameHeaderText,
            stationList = mobilityNetworkStationList,
            isRefreshing = isRefreshing,
            isSystemInDarkTheme = isSystemInDarkTheme(),
            isFavoriteDestination = isTripDestinationFavorite,
            selectedStationId = selectedTripDestinationStationId.orEmpty(),
            onRowHighlight = viewModel::onRowHighlight,
            getRowStyling = viewModel::getRowStyling,
            onPullToRefresh = viewModel::onPullToRefresh,
            onRouletteScrollReady = viewModel::onRouletteScrollReady,
            uiEventFlow = viewModel.uiEventChannel,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
internal fun DestinationListUi(
    modifier: Modifier = Modifier,
    nameHeaderText: String,
    isSystemInDarkTheme: Boolean,
    isRefreshing: Boolean,
    stationList: List<ListItemUiModel>,
    isFavoriteDestination: Boolean,
    selectedStationId: String,
    getRowStyling: (
        AvailabilityLevel,
        IsSelected,
        IsDarkMode,
        Surface,
        OnSurface,
        InverseOnSurface,
    ) -> RowStyling,
    onPullToRefresh: () -> Unit,
    onRowHighlight: (StationId) -> Unit,
    onRouletteScrollReady: () -> Unit,
    uiEventFlow: Flow<ListUiEvent>,
) {
    DestinationListContent(
        modifier =
            modifier
                .testTag(tag = DESTINATION_LIST_CONTENT_TAG),
        stationList = stationList,
        selectedStationId = selectedStationId,
        getRowStyling = getRowStyling,
        onRowHighlight = onRowHighlight,
        isRefreshing = isRefreshing,
        isSystemInDarkTheme = isSystemInDarkTheme,
        onPullToRefresh = onPullToRefresh,
        isFavoriteDestination = isFavoriteDestination,
        nameHeaderText = nameHeaderText,
        onRouletteScrollReady = onRouletteScrollReady,
        uiEventFlow = uiEventFlow,
    )
}

@OptIn(ExperimentalPermissionsApi::class)
@KoverExclude
@Preview
@Composable
private fun OriginListScreenPreview() {
    FindMyBikesTheme {
        DestinationListUi(
            stationList = emptyList(),
            selectedStationId = "id1",
            onRowHighlight = {},
            isRefreshing = false,
            onPullToRefresh = {},
            isSystemInDarkTheme = false,
            isFavoriteDestination = false,
            nameHeaderText = "Lorem ipsum dolor sit amet",
            getRowStyling = { _, _, _, _, _, _ ->
                RowStyling(
                    backgroundColor = Colors.selectedRowBackgroundRed,
                    textColor = Colors.primaryLight,
                    durationAlpha = Alpha.OPAQUE,
                    nameAlpha = Alpha.OPAQUE,
                    availabilityAlpha = Alpha.OPAQUE,
                )
            },
            onRouletteScrollReady = { },
            uiEventFlow = emptyFlow(),
        )
    }
}

internal const val DESTINATION_LIST_CONTENT_TAG = "DestinationList:Content"
