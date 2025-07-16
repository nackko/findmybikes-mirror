/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 13, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import city.ludos.findmybikes.core.design.graphic.Icons
import city.ludos.findmybikes.core.design.layout.Padding
import city.ludos.findmybikes.core.design.layout.Size
import city.ludos.findmybikes.core.design.theme.Alpha
import city.ludos.findmybikes.core.design.theme.Colors
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.AvailabilityCount
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.InverseOnSurface
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.IsDarkMode
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.IsSelected
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.OnSurface
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.RowStyling
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.Surface
import city.ludos.findmybikes.feature.vehiclelist.ui.StationUiModel
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.availability_count_header
import findmybikes.composeapp.generated.resources.walk_duration_header_content_description
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

internal typealias StationId = String

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StationList(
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
    val state = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onPullToRefresh,
        state = state,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = state,
                color = MaterialTheme.colorScheme.secondary,
                containerColor =
                    if (isSystemInDarkTheme) {
                        MaterialTheme.colorScheme.inverseSurface
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                isRefreshing = isRefreshing,
                modifier =
                    Modifier
                        .align(alignment = Alignment.TopCenter),
            )
        },
        modifier =
            modifier
                .testTag(tag = PULL_TO_REFRESH_TAG),
    ) {
        LazyColumn(
            modifier =
                Modifier
                    .testTag(tag = LAZY_COLUMN_TAG),
        ) {
            item {
                Row(
                    modifier =
                        Modifier
                            .testTag(tag = HEADER_ROW_TAG)
                            .background(color = MaterialTheme.colorScheme.inverseSurface)
                            .padding(vertical = Padding.Small.Xs),
                ) {
                    Box(
                        modifier = Modifier.weight(DURATION_COLUMN_WIDTH_PERCENTAGE),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(resource = Icons.walk),
                            contentDescription = stringResource(resource = Res.string.walk_duration_header_content_description),
                            tint = MaterialTheme.colorScheme.inverseOnSurface,
                            modifier =
                                Modifier
                                    .testTag(tag = WALK_ICON_TAG),
                        )
                    }
                    Box(
                        modifier = Modifier.weight(NAME_COLUMN_WIDTH_PERCENTAGE),
                        contentAlignment = Alignment.Center,
                    ) {
                        // Empty for header
                    }
                    Box(
                        modifier = Modifier.weight(VEHICLE_COUNT_COLUMN_WIDTH_PERCENTAGE),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(resource = Res.string.availability_count_header),
                            color = MaterialTheme.colorScheme.inverseOnSurface,
                            fontWeight = FontWeight.Bold,
                            modifier =
                                Modifier
                                    .testTag(tag = VEHICLE_COUNT_HEADER_TAG),
                        )
                    }
                }
            }

            stationList.forEach { station ->
                item {
                    val (
                        background,
                        textColor,
                        durationAlpha,
                        nameAlpha,
                        availabilityAlpha,
                    ) =
                        getRowStyling(
                            station.vehicleCount,
                            station.id == selectedStationId,
                            isSystemInDarkTheme(),
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.onSurface,
                            MaterialTheme.colorScheme.inverseOnSurface,
                        )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier =
                            Modifier
                                .testTag(tag = "$STATION_ROW_TAG_PREFIX${station.id}")
                                .clickable { onRowClick(station.id) }
                                .defaultMinSize(minHeight = Size.Large.Xs)
                                .background(color = background),
                    ) {
                        Box(
                            modifier = Modifier.weight(DURATION_COLUMN_WIDTH_PERCENTAGE),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = station.walkDurationMinutes,
                                fontWeight = FontWeight.Bold,
                                color = textColor,
                                modifier =
                                    Modifier
                                        .testTag(tag = "$DURATION_TAG_PREFIX${station.id}")
                                        .alpha(durationAlpha),
                            )
                        }
                        Box(
                            modifier = Modifier.weight(NAME_COLUMN_WIDTH_PERCENTAGE),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = station.name,
                                textAlign = TextAlign.Center,
                                color = textColor,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier =
                                    Modifier
                                        .testTag(tag = "$NAME_TAG_PREFIX${station.id}")
                                        .alpha(nameAlpha),
                            )
                        }
                        Box(
                            modifier = Modifier.weight(VEHICLE_COUNT_COLUMN_WIDTH_PERCENTAGE),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = station.vehicleCount.toString(),
                                fontWeight = FontWeight.Bold,
                                color = textColor,
                                modifier =
                                    Modifier
                                        .testTag(tag = "$VEHICLE_COUNT_TAG_PREFIX${station.id}")
                                        .alpha(availabilityAlpha),
                            )
                        }
                    }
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
        StationList(
            stationList =
                listOf(
                    StationUiModel(
                        name = "name",
                        id = "TODO()",
                        vehicleCount = 2,
                        walkDurationMinutes = "~3min",
                    ),
                    StationUiModel(
                        name = "name longer nameeee so much longer",
                        id = "id2",
                        vehicleCount = 15,
                        walkDurationMinutes = "~10min",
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

internal const val PULL_TO_REFRESH_TAG = "StationList:PullToRefresh"
internal const val LAZY_COLUMN_TAG = "StationList:LazyColumn"
internal const val HEADER_ROW_TAG = "StationList:Header"
internal const val WALK_ICON_TAG = "StationList:WalkIcon"
internal const val VEHICLE_COUNT_HEADER_TAG = "StationList:BikesHeader"
internal const val STATION_ROW_TAG_PREFIX = "StationList:Row:"
internal const val DURATION_TAG_PREFIX = "StationList:Duration:"
internal const val NAME_TAG_PREFIX = "StationList:Name:"
internal const val VEHICLE_COUNT_TAG_PREFIX = "StationList:VehicleCount:"
