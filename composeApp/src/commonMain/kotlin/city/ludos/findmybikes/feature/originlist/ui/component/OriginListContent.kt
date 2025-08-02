/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 13, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.layout.Padding
import city.ludos.findmybikes.core.design.theme.Alpha
import city.ludos.findmybikes.core.design.theme.Colors
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import city.ludos.findmybikes.feature.originlist.domain.usecase.AvailabilityCount
import city.ludos.findmybikes.feature.originlist.domain.usecase.InverseOnSurface
import city.ludos.findmybikes.feature.originlist.domain.usecase.IsDarkMode
import city.ludos.findmybikes.feature.originlist.domain.usecase.IsSelected
import city.ludos.findmybikes.feature.originlist.domain.usecase.OnSurface
import city.ludos.findmybikes.feature.originlist.domain.usecase.RowStyling
import city.ludos.findmybikes.feature.originlist.domain.usecase.Surface
import city.ludos.findmybikes.feature.originlist.ui.StationUiModel
import org.jetbrains.compose.ui.tooling.preview.Preview

internal typealias StationId = String

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OriginListContent(
    stationList: List<StationUiModel>,
    selectedStationId: String,
    isRefreshing: Boolean,
    isSystemInDarkTheme: Boolean,
    getRowStyling: (
        AvailabilityCount,
        IsSelected,
        IsDarkMode,
        Surface,
        OnSurface,
        InverseOnSurface,
    ) -> RowStyling,
    onPullToRefresh: () -> Unit,
    onRowClick: (StationId) -> Unit,
    modifier: Modifier = Modifier,
) {
    OriginListPullRefreshBox(
        isRefreshing = isRefreshing,
        onPullToRefresh = onPullToRefresh,
        isSystemInDarkTheme = isSystemInDarkTheme,
        modifier = modifier,
    ) {
        LazyColumn(
            modifier =
                Modifier
                    .testTag(tag = LAZY_COLUMN_TAG),
        ) {
            item {
                OriginListHeaderRow(
                    modifier =
                        Modifier
                            .testTag(tag = HEADER_ROW_TAG)
                            .background(color = MaterialTheme.colorScheme.inverseSurface)
                            .padding(vertical = Padding.Small.Xxs),
                )
            }

            stationList.forEach { station ->
                item {
                    OriginListItemRow(
                        station = station,
                        onClick = onRowClick,
                        selectedStationId = selectedStationId,
                        getRowStyling = getRowStyling,
                        modifier =
                            Modifier
                                .testTag(tag = "$STATION_ROW_TAG_PREFIX${station.id}"),
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Preview
@Composable
private fun StationListPreview() {
    FindMyBikesTheme {
        OriginListContent(
            stationList =
                listOf(
                    StationUiModel(
                        name = "name",
                        id = "TODO()",
                        vehicleCount = 2,
                        walkDuration = "~3min",
                    ),
                    StationUiModel(
                        name = "name longer nameeee so much longer",
                        id = "id2",
                        vehicleCount = 15,
                        walkDuration = "~10min",
                    ),
                ),
            onRowClick = {},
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
            onPullToRefresh = { },
            isSystemInDarkTheme = false,
        )
    }
}

internal const val DURATION_COLUMN_WIDTH_PERCENTAGE = 0.2f
internal const val NAME_COLUMN_WIDTH_PERCENTAGE = 0.6f
internal const val VEHICLE_COUNT_COLUMN_WIDTH_PERCENTAGE = 0.2f

internal const val LAZY_COLUMN_TAG = "StationList:LazyColumn"
internal const val HEADER_ROW_TAG = "StationList:Header"
internal const val WALK_ICON_TAG = "StationList:WalkIcon"
internal const val VEHICLE_COUNT_HEADER_TAG = "StationList:BikesHeader"
internal const val STATION_ROW_TAG_PREFIX = "StationList:Row:"
internal const val DURATION_TAG_PREFIX = "StationList:Duration:"
internal const val NAME_TAG_PREFIX = "StationList:Name:"
internal const val VEHICLE_COUNT_TAG_PREFIX = "StationList:VehicleCount:"
