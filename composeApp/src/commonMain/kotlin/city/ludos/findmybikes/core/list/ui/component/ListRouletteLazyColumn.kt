/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 03, 2025 by nackko.
 */

package city.ludos.findmybikes.core.list.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel
import city.ludos.findmybikes.core.domain.list.usecase.InverseOnSurface
import city.ludos.findmybikes.core.domain.list.usecase.IsDarkMode
import city.ludos.findmybikes.core.domain.list.usecase.IsSelected
import city.ludos.findmybikes.core.domain.list.usecase.OnSurface
import city.ludos.findmybikes.core.domain.list.usecase.RowStyling
import city.ludos.findmybikes.core.domain.list.usecase.Surface
import city.ludos.findmybikes.core.list.ui.ListItemUiModel
import city.ludos.findmybikes.feature.originlist.ui.component.LAZY_COLUMN_TAG
import city.ludos.findmybikes.feature.originlist.ui.component.STATION_ROW_TAG_PREFIX

@Composable
fun ListRouletteLazyColumn(
    modifier: Modifier = Modifier,
    listState: LazyListState,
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
) {
    LazyColumn(
        modifier =
            modifier
                .testTag(tag = LAZY_COLUMN_TAG),
        state = listState,
    ) {
        item {
            ListRouletteMapControlHint(
                modifier =
                    Modifier
                        .fillMaxWidth(),
            )
        }
        stationList.forEach { station ->
            item {
                ListRouletteItem(
                    station = station,
                    selectedStationId = selectedStationId,
                    getRowStyling = getRowStyling,
                    durationText = station.duration,
                    availabilityText = station.availabilityCount.toString(),
                    modifier =
                        Modifier
                            .testTag(tag = "$STATION_ROW_TAG_PREFIX${station.id}"),
                )
                HorizontalDivider()
            }
        }
        item {
            ListRouletteBottomPadder(
                modifier =
                    Modifier
                        .fillMaxWidth(),
            )
        }
    }
}
