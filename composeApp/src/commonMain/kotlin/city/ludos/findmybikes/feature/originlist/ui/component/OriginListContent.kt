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
import city.ludos.findmybikes.core.design.component.ListHeaderRow
import city.ludos.findmybikes.core.design.component.ListItemRow
import city.ludos.findmybikes.core.design.component.ListPullRefreshBox
import city.ludos.findmybikes.core.design.graphic.Icons.walk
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
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.availability_count
import findmybikes.composeapp.generated.resources.walk_duration_header_content_description
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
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
    ListPullRefreshBox(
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
                ListHeaderRow(
                    durationIconPainter = painterResource(resource = walk),
                    durationIconContentDescription = stringResource(resource = Res.string.walk_duration_header_content_description),
                    availabilityText = stringResource(resource = Res.string.availability_count), // bad resource name
                    modifier =
                        Modifier
                            .testTag(tag = ORIGIN_CONTENT_HEADER_ROW_TAG)
                            .background(color = MaterialTheme.colorScheme.inverseSurface)
                            .padding(vertical = Padding.Small.Xxs),
                )
            }

            stationList.forEach { station ->
                item {
                    ListItemRow(
                        station = station,
                        onClick = onRowClick,
                        selectedStationId = selectedStationId,
                        getRowStyling = getRowStyling,
                        durationText = station.walkDuration,
                        availabilityText = station.vehicleCount.toString(),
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
internal const val ORIGIN_CONTENT_HEADER_ROW_TAG = "StationList:Header"
internal const val STATION_ROW_TAG_PREFIX = "StationList:Row:"
