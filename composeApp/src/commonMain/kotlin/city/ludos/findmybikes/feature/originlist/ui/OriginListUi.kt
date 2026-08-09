/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 13, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.TextFieldState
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
import city.ludos.findmybikes.feature.originlist.ui.component.OriginListContent
import city.ludos.findmybikes.feature.originlist.view.ListHeaderIcon
import city.ludos.findmybikes.feature.originlist.view.ListHeaderIcon.WALK
import city.ludos.findmybikes.feature.originlist.view.OriginListViewModel
import com.mohamedrejeb.calf.permissions.ExperimentalPermissionsApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.mp.KoinPlatform.getKoin

@OptIn(ExperimentalPermissionsApi::class)
@KoverExclude
@Composable
internal fun OriginListView(
    modifier: Modifier = Modifier,
    onListNameHeaderClick: () -> Unit,
    listState: LazyListState = rememberLazyListState(),
) {
    val viewModel: OriginListViewModel =
        viewModel {
            OriginListViewModel(
                getCurrentMobilityNetworkStationListFlowUseCase = getKoin().get(),
                getRowStylingUseCase = getKoin().get(),
                getUserOriginFlowUseCase = getKoin().get(),
                refreshMobilityNetworkStatusUseCase = getKoin().get(),
                getTripOriginStationFlowUseCase = getKoin().get(),
                setTripOriginStationUseCase = getKoin().get(),
                get20BestTripListUseCaseFlow = getKoin().get(),
                getTripDestinationUseCase = getKoin().get(),
                getStationStatusByIdFlowUseCase = getKoin().get(),
                getTripDestinationStationFlowUseCase = getKoin().get(),
                getCurrentMobilityNetworkIdUseCase = getKoin().get(),
                getFavoriteByIdFlowUseCase = getKoin().get(),
                getTabSelectionFlowUseCase = getKoin().get(),
                isNetworkRequestInFlightUseCase = getKoin().get(),
                setOriginStationFilterActiveUseCase = getKoin().get(),
            )
        }

    val uiState by viewModel.uiState.collectAsState()

    with(uiState) {
        OriginListUi(
            modifier =
                modifier
                    .fillMaxSize(),
            stationList = mobilityNetworkStationList,
            selectedStationId = selectedTripOriginId.orEmpty(),
            onRowHighlight = viewModel::onRowHighlight,
            getRowStyling = viewModel::getRowStyling,
            headerIcon = listHeaderIcon,
            nameHeaderText = uiState.nameHeaderText,
            onRouletteScrollReady = viewModel::onRouletteScrollReady,
            onNameHeaderClick = onListNameHeaderClick,
            uiEventFlow = viewModel.uiEventChannel,
            filterFieldState = viewModel.filterFieldState,
            isFilterFieldVisible = isFilterFieldVisible,
            isNoResultVisible = isNoResultVisible,
            onFilterClearClick = viewModel::onFilterClearClick,
            onFilterFieldFocusChange = viewModel::onFilterFieldFocusChange,
            listState = listState,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
internal fun OriginListUi(
    modifier: Modifier = Modifier,
    nameHeaderText: String,
    headerIcon: ListHeaderIcon,
    stationList: List<ListItemUiModel>,
    selectedStationId: String,
    getRowStyling: (
        AvailabilityLevel,
        IsSelected,
        IsDarkMode,
        Surface,
        OnSurface,
        InverseOnSurface,
    ) -> RowStyling,
    onRowHighlight: (StationId) -> Unit,
    onRouletteScrollReady: () -> Unit,
    onNameHeaderClick: () -> Unit,
    uiEventFlow: Flow<ListUiEvent>,
    filterFieldState: TextFieldState,
    isFilterFieldVisible: Boolean,
    isNoResultVisible: Boolean,
    onFilterClearClick: () -> Unit,
    onFilterFieldFocusChange: (Boolean) -> Unit,
    listState: LazyListState = rememberLazyListState(),
) {
    OriginListContent(
        modifier =
            modifier
                .testTag(tag = ORIGIN_LIST_CONTENT_TAG),
        stationList = stationList,
        selectedStationId = selectedStationId,
        getRowStyling = getRowStyling,
        onRowHighlight = onRowHighlight,
        headerIcon = headerIcon,
        nameHeaderText = nameHeaderText,
        onRouletteScrollReady = onRouletteScrollReady,
        onNameHeaderClick = onNameHeaderClick,
        uiEventFlow = uiEventFlow,
        filterFieldState = filterFieldState,
        isFilterFieldVisible = isFilterFieldVisible,
        isNoResultVisible = isNoResultVisible,
        onFilterClearClick = onFilterClearClick,
        onFilterFieldFocusChange = onFilterFieldFocusChange,
        listState = listState,
    )
}

@OptIn(ExperimentalPermissionsApi::class)
@KoverExclude
@Preview
@Composable
private fun OriginListScreenPreview() {
    FindMyBikesTheme {
        OriginListUi(
            stationList = emptyList(),
            selectedStationId = "id1",
            onRowHighlight = {},
            headerIcon = WALK,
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
            onNameHeaderClick = { },
            filterFieldState = TextFieldState(),
            isFilterFieldVisible = true,
            isNoResultVisible = false,
            onFilterClearClick = { },
            onFilterFieldFocusChange = { },
        )
    }
}

internal const val PROGRESS_TAG = "OriginListScreen:Progress"
internal const val ERROR_TAG = "OriginListScreen:Error"
internal const val ORIGIN_LIST_CONTENT_TAG = "OriginListScreen:StationList"
