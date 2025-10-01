/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 03, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationlist.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.graphic.Icons
import city.ludos.findmybikes.core.design.layout.Padding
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
import city.ludos.findmybikes.core.list.ui.component.ListHeaderRow
import city.ludos.findmybikes.core.list.ui.component.ListPullRefreshBox
import city.ludos.findmybikes.core.list.ui.component.ListRoulette
import city.ludos.findmybikes.core.list.ui.component.StationId
import city.ludos.findmybikes.core.list.view.ListUiEvent
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.dock_availability_count
import findmybikes.composeapp.generated.resources.walk_duration_header_content_description
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DestinationListContent(
    modifier: Modifier = Modifier,
    nameHeaderText: String,
    stationList: List<ListItemUiModel>,
    selectedStationId: String,
    isRefreshing: Boolean,
    isSystemInDarkTheme: Boolean,
    isFavoriteDestination: Boolean,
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
    ListPullRefreshBox(
        isRefreshing = isRefreshing,
        onPullToRefresh = onPullToRefresh,
        isSystemInDarkTheme = isSystemInDarkTheme,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier,
        ) {
            ListHeaderRow(
                durationIconPainter =
                    painterResource(
                        resource =
                            if (isFavoriteDestination) Icons.Pin.Favorite.inverse else Icons.Pin.Search.inverse,
                    ),
                durationIconContentDescription = stringResource(resource = Res.string.walk_duration_header_content_description), // nope
                availabilityIconPainter = painterResource(resource = Icons.Bike.Dashed.default),
                availabilityIconContentDescription = stringResource(resource = Res.string.dock_availability_count),
                nameText = nameHeaderText,
                modifier =
                    Modifier
                        .testTag(tag = DESTINATION_CONTENT_HEADER_ROW_TAG)
                        .background(color = MaterialTheme.colorScheme.inverseSurface)
                        .padding(vertical = Padding.Small.Xxs),
            )

            ListRoulette(
                stationList = stationList,
                onRowHighlight = onRowHighlight,
                selectedStationId = selectedStationId,
                getRowStyling = getRowStyling,
                onRouletteScrollReady = onRouletteScrollReady,
                uiEventFlow = uiEventFlow,
            )
        }
    }
}

@Preview
@Composable
private fun StationListPreview() {
    FindMyBikesTheme {
        DestinationListContent(
            stationList =
                listOf(
                    ListItemUiModel(
                        name = "name",
                        id = "TODO()",
                        availabilityCount = 2,
                        duration = "~3min",
                    ),
                    ListItemUiModel(
                        name = "name longer nameeee so much longer",
                        id = "id2",
                        availabilityCount = 15,
                        duration = "~10min",
                    ),
                ),
            onRowHighlight = {},
            selectedStationId = "",
            getRowStyling = { _, _, _, _, _, _ ->
                RowStyling(
                    backgroundColor = Colors.selectedRowBackgroundRed,
                    textColor = Colors.primaryLight,
                    durationAlpha = Alpha.OPAQUE,
                    nameAlpha = Alpha.OPAQUE,
                    availabilityAlpha = Alpha.OPAQUE,
                )
            },
            isRefreshing = false,
            isFavoriteDestination = false,
            onPullToRefresh = { },
            isSystemInDarkTheme = false,
            nameHeaderText = "name",
            onRouletteScrollReady = { },
            uiEventFlow = emptyFlow(),
        )
    }
}

internal const val DESTINATION_CONTENT_HEADER_ROW_TAG = "StationList:DestinationHeader"
