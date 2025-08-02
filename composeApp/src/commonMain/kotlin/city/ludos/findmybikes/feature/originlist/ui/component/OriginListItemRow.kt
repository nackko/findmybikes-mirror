/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 02, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.ui.component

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
import city.ludos.findmybikes.core.design.layout.Size
import city.ludos.findmybikes.feature.originlist.domain.usecase.AvailabilityCount
import city.ludos.findmybikes.feature.originlist.domain.usecase.InverseOnSurface
import city.ludos.findmybikes.feature.originlist.domain.usecase.IsDarkMode
import city.ludos.findmybikes.feature.originlist.domain.usecase.IsSelected
import city.ludos.findmybikes.feature.originlist.domain.usecase.OnSurface
import city.ludos.findmybikes.feature.originlist.domain.usecase.RowStyling
import city.ludos.findmybikes.feature.originlist.domain.usecase.Surface
import city.ludos.findmybikes.feature.originlist.ui.StationUiModel

@Composable
internal fun OriginListItemRow(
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
                .defaultMinSize(minHeight = Size.Large.Xs)
                .background(color = background),
    ) {
        Box(
            modifier =
                Modifier
                    .weight(DURATION_COLUMN_WIDTH_PERCENTAGE),
            contentAlignment = Alignment.Center,
        ) {
            OriginListContentItemDuration(
                text = station.walkDuration,
                textColor = textColor,
                textAlpha = durationAlpha,
                modifier =
                    Modifier
                        .testTag(tag = "$DURATION_TAG_PREFIX${station.id}"),
            )
        }
        Box(
            modifier = Modifier.weight(NAME_COLUMN_WIDTH_PERCENTAGE),
            contentAlignment = Alignment.Center,
        ) {
            OriginListContentItemName(
                text = station.name,
                textColor = textColor,
                textAlpha = nameAlpha,
                modifier =
                    Modifier
                        .testTag(tag = "$NAME_TAG_PREFIX${station.id}"),
            )
        }
        Box(
            modifier = Modifier.weight(VEHICLE_COUNT_COLUMN_WIDTH_PERCENTAGE),
            contentAlignment = Alignment.Center,
        ) {
            OriginListContentItemAvailability(
                text = station.vehicleCount.toString(),
                textColor = textColor,
                textAlpha = availabilityAlpha,
                modifier =
                    Modifier
                        .testTag(tag = "$VEHICLE_COUNT_TAG_PREFIX${station.id}"),
            )
        }
    }
}
