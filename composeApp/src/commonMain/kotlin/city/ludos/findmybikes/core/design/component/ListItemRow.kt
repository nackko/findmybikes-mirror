/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 02, 2025 by nackko.
 */

package city.ludos.findmybikes.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.layout.Size.Large
import city.ludos.findmybikes.feature.originlist.domain.usecase.AvailabilityCount
import city.ludos.findmybikes.feature.originlist.domain.usecase.InverseOnSurface
import city.ludos.findmybikes.feature.originlist.domain.usecase.IsDarkMode
import city.ludos.findmybikes.feature.originlist.domain.usecase.IsSelected
import city.ludos.findmybikes.feature.originlist.domain.usecase.OnSurface
import city.ludos.findmybikes.feature.originlist.domain.usecase.RowStyling
import city.ludos.findmybikes.feature.originlist.domain.usecase.Surface
import city.ludos.findmybikes.feature.originlist.ui.StationUiModel
import city.ludos.findmybikes.feature.originlist.ui.component.DURATION_COLUMN_WIDTH_PERCENTAGE
import city.ludos.findmybikes.feature.originlist.ui.component.NAME_COLUMN_WIDTH_PERCENTAGE
import city.ludos.findmybikes.feature.originlist.ui.component.StationId
import city.ludos.findmybikes.feature.originlist.ui.component.VEHICLE_COUNT_COLUMN_WIDTH_PERCENTAGE

@Composable
fun ListItemRow(
    station: StationUiModel,
    onClick: (StationId) -> Unit,
    selectedStationId: StationId,
    getRowStyling: (
        AvailabilityCount,
        IsSelected,
        IsDarkMode,
        Surface,
        OnSurface,
        InverseOnSurface,
    ) -> RowStyling,
    durationText: String,
    availabilityText: String,
    modifier: Modifier = Modifier,
) {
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
            modifier
                .clickable { onClick(station.id) }
                .defaultMinSize(minHeight = Large.Xs)
                .background(color = background),
    ) {
        Box(
            modifier =
                Modifier
                    .weight(DURATION_COLUMN_WIDTH_PERCENTAGE),
            contentAlignment = Alignment.Center,
        ) {
            ListContentItemDuration(
                text = durationText,
                textColor = textColor,
                textAlpha = durationAlpha,
                modifier =
                    Modifier
                        .testTag(tag = "${LIST_ITEM_DURATION_TAG_PREFIX}${station.id}"),
            )
        }
        Box(
            modifier = Modifier.weight(NAME_COLUMN_WIDTH_PERCENTAGE),
            contentAlignment = Alignment.Center,
        ) {
            ListContentItemName(
                text = station.name,
                textColor = textColor,
                textAlpha = nameAlpha,
                modifier =
                    Modifier
                        .testTag(tag = "${LIST_ITEM_NAME_TAG_PREFIX}${station.id}"),
            )
        }
        Box(
            modifier = Modifier.weight(VEHICLE_COUNT_COLUMN_WIDTH_PERCENTAGE),
            contentAlignment = Alignment.Center,
        ) {
            ListContentItemAvailability(
                text = availabilityText,
                textColor = textColor,
                textAlpha = availabilityAlpha,
                modifier =
                    Modifier
                        .testTag(tag = "${LIST_ITEM_AVAILABILITY_TAG_PREFIX}${station.id}"),
            )
        }
    }
}

internal const val LIST_ITEM_DURATION_TAG_PREFIX = "ListItemRow:Duration:"
internal const val LIST_ITEM_NAME_TAG_PREFIX = "ListItemRow:Name:"
internal const val LIST_ITEM_AVAILABILITY_TAG_PREFIX = "ListItemRow:Availability:"
